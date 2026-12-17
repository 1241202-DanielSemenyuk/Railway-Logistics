#include "../../COMMONS/structs/log.h"
#include <stdlib.h>

void destroy_log(Log* log) {
    if (!log) return;
    free(log->username);
    free(log->action);
    free(log->timestamp);
    free(log);
}