#include "read_unsigned_int.h"
#include "../../COMMONS/commons.h"
#include "read_string.h"
#include <stdlib.h>

ERROR read_unsigned_int(const char* prompt, unsigned int* value) {
    if (!value) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_NULL_RESULT};
        return err;
    }

    char* str = NULL;
    // Utilize read_string to safely get input
    ERROR err = read_string(prompt, &str);
    
    if (err.error_code != DEFAULT_SUCCESS) {
        return err;
    }
    
    if (!str) {
        // Unexpected state: success but null string
        ERROR err_null = {DEFAULT_ERROR, ERR_MSG_READ_INPUT}; 
        return err_null;
    }
    
    // Convert string to integer
    // Note: atoi returns 0 if conversion fails.
    *value = (unsigned int)atoi(str);
    free(str);
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}