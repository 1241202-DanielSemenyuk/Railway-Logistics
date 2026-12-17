

#include <time.h>
#include <stdlib.h>

#define TIMESTAMP_FORMAT "%Y-%m-%d %H:%M:%S"
#define TIMESTAMP_BUFFER_SIZE 20

char* create_timestamp() {
    time_t now = time(NULL);
    struct tm* t = localtime(&now);

    char* buffer = malloc(TIMESTAMP_BUFFER_SIZE);
    if (!buffer) return NULL;

    strftime(buffer, TIMESTAMP_BUFFER_SIZE, TIMESTAMP_FORMAT, t);
    return buffer;
}