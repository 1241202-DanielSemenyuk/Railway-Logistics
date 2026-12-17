#ifndef LOG_FILTERED_H
#define LOG_FILTERED_H

#include "../../COMMONS/structs/system.h"

#include "../../COMMONS/commons.h"

ERROR write_filtered_logs(System* system, const char* username, char** out_path);

#endif
