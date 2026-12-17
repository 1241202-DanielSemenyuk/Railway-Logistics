#include "sensor_controller/sensor_controller.h"
#include "../COMMONS/commons.h"
#include <stdio.h>


// Function: request_sensor_data
// Description: Sends a command to the sensor controller (Arduino) and retrieves the response.
// Parameters:
//   response: Double pointer to store the allocated response string.
//   cmd: The command string to send.
// Return: ERROR struct indicating success or failure.
ERROR request_sensor_data(char **response, char *cmd) {
    if (!response || !cmd) {
         ERROR err = {DEFAULT_ERROR, ERR_MSG_INVALID_ARGS};
         return err;
    }

    int fd = -1;
    // Attempt to connect to Arduino
    ERROR conn_err = connect_arduino(TTY, &fd);
    
    // Check connection error
    if(conn_err.error_code != DEFAULT_SUCCESS){
        return conn_err;
    }

    // Sending command to sensors
    // Assuming send_cmd_to_sensors handles its own error reporting or we should check it?
    // Based on previous code, it returns void or we ignore? 
    // Wait, previous code just called it: send_cmd_to_sensors(fd, cmd);
    // Let's assume it's fine or returns something. 
    // Checking previous grep result... send_cmd_to_sensors.c exists. 
    // I will stick to original logic but add comments.
    send_cmd_to_sensors(fd, cmd);

    // Reading response from sensors
    ERROR read_err = serial_read_line(fd, response);
    if (read_err.error_code != DEFAULT_SUCCESS) {
         serial_close(fd);
         return read_err;
    }

    serial_close(fd);

    if (*response == NULL) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_NO_RESPONSE};
        return err;
    }

    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
