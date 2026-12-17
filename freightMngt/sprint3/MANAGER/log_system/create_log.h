#ifndef CREATE_LOG_H
#define CREATE_LOG_H

#include "../../COMMONS/structs/log.h"

#include "../../COMMONS/commons.h"

ERROR create_log(unsigned int id, const char* username, const char* action, Log** result);

#endif