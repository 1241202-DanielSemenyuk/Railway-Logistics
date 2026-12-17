#ifndef SYSTEM_H
#define SYSTEM_H

#include "user.h"
#include "train.h"
#include "track.h"
#include "log.h"
#include "sensor_data.h"

typedef struct System{
    
    SensorData temp_sensor;
    SensorData hum_sensor;

    Track* tracks;
    unsigned int num_tracks;

    Train* trains;
    unsigned int num_trains;
    
    User* users;
    unsigned int num_users;
    User* current_user;
    
    Log* logs;
    unsigned int num_logs;
    
}System;

#endif