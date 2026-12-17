#include "read_char.h"
#include <stdio.h>

char read_char(char *message) {
    char value;
    printf("%s", message);
    scanf(" %c", &value);
    return value;
}
