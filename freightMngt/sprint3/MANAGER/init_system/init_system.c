#include "init_system.h"
#include "../../COMMONS/constants.h"
#include "../../MANAGER/railway_manager_system/initialize_track_lights.h"

/**
 * @brief Initializes the system by loading data from files.
 * 
 * @param system Pointer to the System struct.
 */
ERROR init_system(System* system) {
    if (system == NULL) {
        ERROR err = {DEFAULT_ERROR, "Error: System pointer is NULL."};
        return err;
    }

    system->tracks = NULL;
    system->trains = NULL;
    system->temp_sensor.buffer.buffer = NULL;
    system->hum_sensor.buffer.buffer = NULL;
    system->temp_sensor.unit = NULL;
    system->hum_sensor.unit = NULL;
    system->temp_sensor.filtered_value = 0;
    system->hum_sensor.filtered_value = 0;
    system->users = NULL;
    system->current_user = NULL;
    system->logs = NULL;

    ERROR err;

    err = load_trains(system, TRAIN_FILE);
    if (err.error_code != DEFAULT_SUCCESS) return err;

    err = load_user(system, USER_FILE);
    if (err.error_code != DEFAULT_SUCCESS) return err;

    err = load_tracks(system, TRACK_FILE);
    if (err.error_code != DEFAULT_SUCCESS) return err;

    err = load_sensors(system, SENSOR_FILE);
    if (err.error_code != DEFAULT_SUCCESS) return err;

    err = load_logs(system, LOG_FILE);
    if (err.error_code != DEFAULT_SUCCESS) return err;

    initialize_track_lights(system);

    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}