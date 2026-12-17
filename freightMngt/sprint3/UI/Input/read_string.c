#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "trim.h"
#include "read_string.h"


ERROR read_string(const char *message, char** result) {
    if (!result) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_NULL_RESULT};
        return err;
    }
    
    printf("%s", message);

    // Allocate buffer dynamically (avoid stack VLAs or fixed large arrays on stack)
    char *buffer = (char*)malloc(1024 * sizeof(char));
    if (!buffer) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_STRING};
        return err;
    }

    // Read string (limited to 1023 chars to prevent overflow)
    if (scanf("%1023s", buffer) != 1) {
        free(buffer);
        ERROR err = {DEFAULT_ERROR, ERR_MSG_READ_INPUT};
        return err;
    }

    // Allocate memory exactly for the string size
    char *out = malloc(strlen(buffer) + 1);
    if (!out) {
        free(buffer);
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_STRING};
        return err;
    }

    strcpy(out, buffer);
    trim(out);
    
    free(buffer);

    *result = out;
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
