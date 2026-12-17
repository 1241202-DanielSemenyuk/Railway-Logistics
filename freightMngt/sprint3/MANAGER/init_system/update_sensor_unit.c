#include "../../COMMONS/commons.h"
#include <stdlib.h>
#include <string.h>

// Function: update_sensor_unit
// Description: Updates the unit string for a sensor structure.
// Parameters:
//   sensor: Pointer to the SensorData struct.
//   new_unit: The new unit string.
// Return: ERROR struct.
ERROR update_sensor_unit(SensorData* sensor, const char* new_unit) {
    if (!sensor || !new_unit) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_INVALID_INPUT};
        return err;
    }

    if (sensor->unit != NULL) {
        free(sensor->unit);
        sensor->unit = NULL;
    }

    sensor->unit = malloc(strlen(new_unit) + 1);
    if (sensor->unit) {
        strcpy(sensor->unit, new_unit);
    } else {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_UNIT};
        return err;
    }
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
