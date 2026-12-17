#include "../COMMONS/commons.h"
#include "format_command.h"
#include "../SENSORS/sensor_controller/sensor_controller.h"
#include <stdlib.h>


// Function: change_track_light
// Description: Changes the physical light signal for a track by sending a command to the controller.
// Parameters:
//   signal: The `LightSignal` enum value representing the color/state.
//   track: The track identifier.
// Return: ERROR struct indicating success or failure.
ERROR change_track_light(const LightSignal signal, const unsigned int track) {
    
    char* color = light_to_str(signal);

    if(color == NULL){
        ERROR err = {DEFAULT_ERROR, ERR_MSG_INVALID_COLOR};
        return err;
    }
    char* cmd = malloc(sizeof(char) * 8);
    
    if(!cmd) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_CMD};
        return err;
    }

    // Format the command string
    if(!format_command(color, track, cmd)){
        free(cmd);
        ERROR err = {DEFAULT_ERROR, ERR_MSG_FORMAT_CMD};
        return err;
    }

    int fd = -1;
    // Connect to Arduino
    ERROR conn_err = connect_arduino(TTY, &fd);

    // Check connection error
    if(conn_err.error_code != DEFAULT_SUCCESS){
        free(cmd);
        return conn_err;
    }

    // Sending command to sensors/actuators
    ERROR send_err = send_cmd_to_sensors(fd, cmd);
    if (send_err.error_code != DEFAULT_SUCCESS) {
        free(cmd);
        serial_close(fd);
        return send_err;
    }

    free(cmd);
    serial_close(fd);

    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}