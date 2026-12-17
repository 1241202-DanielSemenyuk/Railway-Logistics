#ifndef GET_LOGS_BY_USER_H
#define GET_LOGS_BY_USER_H

#include "../../COMMONS/commons.h"

ERROR get_logs_by_user(Log* logs, int num_logs, const char* username, Log*** out_logs, int* out_count);

#endif