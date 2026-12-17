#ifndef LOG_SYSTEM_H
#define LOG_SYSTEM_H

#include "../../COMMONS/structs/user.h"
#include "../../COMMONS/structs/log.h"

#include "../../COMMONS/commons.h"

ERROR log_action(User* current_user, Log** logs, unsigned int* num_logs, const char* action);

#endif
