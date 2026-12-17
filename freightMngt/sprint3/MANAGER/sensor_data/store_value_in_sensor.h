#ifndef STORE_VALUE_IN_SENSOR_H
#define STORE_VALUE_IN_SENSOR_H

#include "../../COMMONS/structs/circular_buffer.h"
#include "../../COMMONS/commons.h" 
#include "enqueue.h"

ERROR store_value_in_sensor(CircularBuffer* buffer, int value);

#endif
