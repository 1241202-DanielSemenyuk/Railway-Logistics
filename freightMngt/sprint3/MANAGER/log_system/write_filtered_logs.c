#include "write_filtered_logs.h"
#include "get_logs_by_user.h" // Assuming this is where the new function is declared
#include "write_log.h"
#include <stdio.h>
#include <string.h>
#include <stdlib.h>
#include "../../UI/Input/trim.h"
#include "../../COMMONS/commons.h"


#define FILENAME_MAX_SIZE 256
#define FILTERED_FILE_NAME "FILES/%s_logs.txt"

// Function: write_filtered_logs
// Description: Filters logs by a specific username and writes them to a file.
// Parameters:
//   system: Pointer to the central System struct containing all logs.
//   username: The username to filter logs by.
//   out_path: Pointer to a string to return the path of the created file.
// Return: ERROR struct indicating success or failure.
ERROR write_filtered_logs(System* system, const char* username, char** out_path) {
    
    // Validate inputs
    if (!system || !username || !out_path) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_INVALID_INPUT};
        return err;
    }

    Log** user_logs = NULL;
    int count = 0;

    // 1. Get the specific logs for this user using the helper function
    // Pass &user_logs because the function modifies the pointer to allocate the array
    ERROR err = get_logs_by_user(system->logs, system->num_logs, username, &user_logs, &count);
    if (err.error_code != DEFAULT_SUCCESS) {
        return err;
    }
    
    // Check if count is 0 (no logs found)
    if (count == 0 || user_logs == NULL) {
        // Return success but indicate 'No logs to write' in the message, without creating a file.
        ERROR success = {DEFAULT_SUCCESS, SUCCESS_MSG_NO_LOGS};
        return success;
    }

    // 2. Allocate memory for the output path string
    *out_path = malloc(FILENAME_MAX_SIZE);
    if (!*out_path) {
        free(user_logs); // Clean up the array we just got before returning
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_PATH};
        return err;
    }

    // 3. Construct the filename
    snprintf(*out_path, FILENAME_MAX_SIZE, FILTERED_FILE_NAME, username);

    // 4. Open the file for writing
    FILE* out = fopen(*out_path, "w");
    if (!out) {
        // Cleanup on failure
        free(*out_path);
        *out_path = NULL;
        free(user_logs); // Clean up the log array
        ERROR err = {DEFAULT_ERROR, ERR_MSG_OPEN_OUT_FILE};
        return err;
    }

    // 5. Write the retrieved logs to the file
    ERROR first_error = {DEFAULT_SUCCESS, OK_MSG};
    int error_occurred = 0;

    for (int i = 0; i < count; i++) {
        // Write each log entry to the file
        ERROR write_err = write_log(out, user_logs[i]);
        if (write_err.error_code != DEFAULT_SUCCESS) {
            // If writing a log fails, record the error and mark occurrence
            if (!error_occurred) {
                first_error = write_err;
                error_occurred = 1;
            }
            // We choose to continue trying to write remaining logs
        }
    }

    fclose(out);

    // 6. Free the array of pointers allocated by get_logs_by_user
    // Note: We do NOT free the Log contents themselves, as they point to system memory managed elsewhere
    free(user_logs);

    if (error_occurred) {
        // Return the first error encountered during writing
        return first_error;
    }

    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}