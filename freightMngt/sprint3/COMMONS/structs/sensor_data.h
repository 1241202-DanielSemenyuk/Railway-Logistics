#ifndef SENSOR_DATA_H
#define SENSOR_DATA_H

#include "circular_buffer.h"

typedef struct SensorData{
    CircularBuffer buffer;
    unsigned int window;
    int filtered_value;
    char* unit;
}SensorData;

#endif