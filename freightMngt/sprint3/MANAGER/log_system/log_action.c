#include "../../COMMONS/commons.h"
#include "log_action.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "destroy_log.h"
#include "create_log.h"
#include "write_log.h"


// Function: log_action
// Description: Logs an action performed by a user, creating a new Log entry and appending it to the logs array and file.
// Parameters:
//   current_user: Pointer to the User performing the action.
//   logs: Double pointer to the array of logs (to allow reallocation).
//   num_logs: Pointer to the number of logs (to be incremented).
//   action: The string describing the action.
// Return: ERROR struct indicating success or failure.
ERROR log_action(User* current_user, Log** logs, unsigned int* num_logs, const char* action) {

    // 1. Allocate memory in the system array (referenced by pointer)
    Log* temp_logs;
    if (*logs == NULL) {
        temp_logs = malloc(sizeof(Log));
    } else {
        temp_logs = realloc(*logs, sizeof(Log) * (*num_logs + 1));
    }

    if (!temp_logs) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_LOGS};
        return err;
    }
    *logs = temp_logs;

    // 2. Determine ID and Username
    unsigned int next_id = 1;
    if (*num_logs > 0) {
        next_id = (*logs)[*num_logs - 1].identifier + 1;
    }
    
    const char* username = current_user ? current_user->username : "UNKNOWN";

    // 3. Create the Log structure
    Log* new_log_ptr = NULL;
    ERROR err_create = create_log(next_id, username, action, &new_log_ptr);
    if (err_create.error_code != DEFAULT_SUCCESS) {
        return err_create;
    }

    // 4. Transfer ownership to the array
    (*logs)[*num_logs] = *new_log_ptr;
    
    // Free the temporary container pointer only (content checked into proper memory space by create_log?)
    // Wait, check create_log. It performs strdup for contents.
    // The '*new_log_ptr' struct itself was malloced in create_log.
    // We are copying the struct *value* into the array `(*logs)[*num_logs] = *new_log_ptr`.
    // So we must free the `new_log_ptr` struct itself.
    free(new_log_ptr);

    // 5. Write to file
    FILE* file = fopen(LOG_FILE, "a");
    if (file) {
        Log* stored_log = &(*logs)[*num_logs];
        ERROR err_write = write_log(file, stored_log);
        fclose(file); 
        if (err_write.error_code != DEFAULT_SUCCESS) {
             return err_write;
        }
    } else {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_OPEN_LOG_FILE};
        return err;
    }

    // 6. Update the counter
    (*num_logs)++;

    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}