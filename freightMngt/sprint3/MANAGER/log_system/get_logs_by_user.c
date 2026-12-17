#include "get_logs_by_user.h"
#include "../../COMMONS/commons.h"
#include <stdlib.h>
#include <string.h>

// Returns 1 if logs were found, 0 otherwise.
// 'out_logs' is passed by reference (Log***) to modify the caller's pointer.

ERROR get_logs_by_user(Log* logs, int num_logs, const char* username, Log*** out_logs, int* out_count) {
    
    // Validate inputs
    if (!logs || !username || !out_logs || !out_count) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_INVALID_INPUT};
        return err;
    }

    // Initialize outputs
    *out_logs = NULL;
    *out_count = 0;

    int match_count = 0;

    // First pass: Count matching logs
    for (int i = 0; i < num_logs; i++) {
        if (strcmp(logs[i].username, username) == 0) {
            match_count++;
        }
    }

    if (match_count == 0) {
        // No matches found
        ERROR success = {DEFAULT_SUCCESS, ERR_MSG_NO_LOGS_FOUND};
        return success;
    }

    // Allocate memory for the list of pointers
    // Allocating exactly what is needed avoids repeated reallocations
    Log** temp_list = malloc(match_count * sizeof(Log*));
    if (!temp_list) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_TEMP_LIST};
        return err;
    }

    // Second pass: Populate the list
    int current_idx = 0;
    for (int i = 0; i < num_logs; i++) {
        if (strcmp(logs[i].username, username) == 0) {
            temp_list[current_idx] = &logs[i];
            current_idx++;
        }
    }

    // Success: Assign values to output parameters
    *out_logs = temp_list;
    *out_count = match_count;

    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}