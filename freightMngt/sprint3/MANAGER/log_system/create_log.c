#include "create_log.h"
#include "../../COMMONS/commons.h"
#include "create_timestamp.h"
#include <stdlib.h>
#include <string.h>



// Function: create_log
// Description: Creates a new Log struct in dynamic memory.
// Parameters:
//   id: The unique identifier for the log.
//   username: The username associated with the action.
//   action: The action string.
//   result: Double pointer to store the newly created Log struct.
// Return: ERROR struct indicating success or failure.
ERROR create_log(unsigned int id, const char* username, const char* action, Log** result) {
    if (result == NULL) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_RESULT_PTR_NULL};
        return err;
    }

    Log* log = malloc(sizeof(Log));
    if (!log) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_LOG};
        return err;
    }

    log->identifier = id;

    // Check if user exists, otherwise default to "UNKNOWN"
    // Use strdup (malloc) for string fields
    log->username = strdup(username ? username : "UNKNOWN");
    log->action = strdup(action);
    log->timestamp = create_timestamp();

    *result = log;
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}