#include "../../COMMONS/commons.h"
#include "store_value_in_sensor.h"
#include "extract_data.h"
#include "apply_moving_median.h"
#include "update_sensor_unit.h"
#include <stdlib.h>
#include <stdio.h>
#include <string.h>


#define BUFFER_SIZE 32

// Function: process_sensor_data
// Description: Stores a raw value, applies median filtering, and updates the filtered value.
// Parameters:
//   sensor: Pointer to the SensorData struct.
//   raw_value: The new raw reading.
// Return: ERROR struct.
ERROR process_sensor_data(SensorData* sensor, int raw_value) {
    if (!sensor) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_SENSOR_NULL};
        return err;
    }

    // Store raw value
    ERROR err_store = store_value_in_sensor(&sensor->buffer, raw_value);
    if (err_store.error_code != DEFAULT_SUCCESS) return err_store;

    // Filter value
    int filtered = 0;
    ERROR err_median = apply_moving_median(&sensor->buffer, sensor->window, &filtered);
    if (err_median.error_code != DEFAULT_SUCCESS) return err_median;

    sensor->filtered_value = filtered;

    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}

// Function: save_data
// Description: Parses sensor response string, processes data, and updates system state.
// Parameters:
//   system: Pointer to the central System struct.
//   response: The raw response string from sensors.
// Return: ERROR struct.
ERROR save_data(System* system, char* response) {
    int raw_temp, raw_hum;
    char* tempUnit = malloc(sizeof(char) * BUFFER_SIZE);
    char* humUnit = malloc(sizeof(char) * BUFFER_SIZE);

    if (tempUnit == NULL || humUnit == NULL) {
        if(tempUnit) free(tempUnit);
        if(humUnit) free(humUnit);
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_UNIT};
        return err;
    }

    char flag = 1;

    // 1. Extract raw data from string
    flag &= extract_data(response, TEMPERATURE_KEYWORD, tempUnit, &raw_temp);
    flag &= extract_data(response, HUMIDITY_KEYWORD, humUnit, &raw_hum);

    if (flag) {
        // 2 & 3. Process Data (Store + Filter)
        process_sensor_data(&system->temp_sensor, raw_temp);
        process_sensor_data(&system->hum_sensor, raw_hum);

        // Store units
        update_sensor_unit(&system->temp_sensor, tempUnit);
        update_sensor_unit(&system->hum_sensor, humUnit);

    } else {
        free(tempUnit);
        free(humUnit);
        ERROR err = {DEFAULT_ERROR, ERR_MSG_EXTRACT_DATA};
        return err;
    }

    free(tempUnit);
    free(humUnit);
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}