#include "write_log.h"
#include "../../COMMONS/commons.h"



// Function: write_log
// Description: Writes a single Log entry to the given file in a formatted string.
// Parameters:
//   file: Pointer to the open file stream.
//   log: Pointer to the Log entry to write.
// Return: ERROR struct indicating success or failure.
ERROR write_log(FILE* file, const Log* log) {
    if (file && log) {
        if (fprintf(file, "%u ; %s ; %s ; %s\n",
                log->identifier,
                log->username,
                log->timestamp,
                log->action) < 0) {
            ERROR err = {DEFAULT_ERROR, ERR_MSG_WRITE_LOG};
            return err;
        }
    } else {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_POINTER_NULL};
        return err;
    }
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
