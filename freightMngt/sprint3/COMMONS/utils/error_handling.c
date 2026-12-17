#include <stdio.h>
#include "error_handling.h"
#include "../constants.h"

void print_error(ERROR err) {
    if (err.error_code != DEFAULT_SUCCESS) {
        printf("Error Code %u: %s\n", err.error_code, err.message);
    }
}
