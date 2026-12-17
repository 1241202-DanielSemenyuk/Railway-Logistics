#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../../COMMONS/commons.h"


// Function: load_sensors
// Description: Loads sensor configuration (temperature/humidity) from a file.
// Parameters:
//   system: Pointer to the central System struct.
//   filename: Path to the sensor configuration file.
// Return: ERROR struct.
ERROR load_sensors(System* system, const char* filename) {
    int count = 0;
    // Read all lines from the file
    char** lines = read_all_lines(filename, &count);
    if (!lines) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_READ_LINES};
        return err;
    }

    int temp_loaded = 0;
    int hum_loaded = 0;

    for (int i = 0; i < count; i++) {
        char* line = lines[i];
        if (strlen(line) == 0) continue;

        // Determine sensor type from first token
        char* token = strtok(line, ";");
        if (token != NULL) {
            SensorData* sensor = NULL;
            int is_temp = 0;

            if (strcmp(token, TEMPERATURE_KEYWORD) == 0) {
                if (temp_loaded) continue; // Skip duplicate
                sensor = &system->temp_sensor;
                is_temp = 1;
            } else if (strcmp(token, HUMIDITY_KEYWORD) == 0) {
                if (hum_loaded) continue; // Skip duplicate
                sensor = &system->hum_sensor;
                is_temp = 0;
            } else {
                continue; // Unknown sensor type
            }

            if (sensor != NULL) {
                char* nelem_str = strtok(NULL, ";");
                char* window_str = strtok(NULL, ";");

                if (nelem_str && window_str) {
                    int nelem = atoi(nelem_str);
                    int window = atoi(window_str);

                    // Validate positive values
                    if (nelem <= 0 || window <= 0) continue;

                    // Free if already allocated (safety, though system init should be clean)
                    if (sensor->buffer.buffer) free(sensor->buffer.buffer);

                    // Allocate memory for sensor buffer
                    sensor->buffer.buffer = (int*)malloc(nelem * sizeof(int));
                    if (sensor->buffer.buffer == NULL) {
                        free_lines(lines, count);
                        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_SENSOR};
                        return err;
                    }
                    sensor->buffer.length = nelem;
                    sensor->buffer.nelem = 0;
                    sensor->buffer.head = 0;
                    sensor->buffer.tail = 0;
                    sensor->window = (unsigned int)window;

                    if (is_temp) temp_loaded = 1;
                    else hum_loaded = 1;
                }
            }
        }
    }

    free_lines(lines, count);
    
    // Check if both required sensors were loaded
    if (!temp_loaded || !hum_loaded) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MISSING_SENSORS};
        return err;
    }

    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}