#include "send_cmd_to_sensors.h"
#include "../../COMMONS/commons.h"
#include <unistd.h>
#include <string.h>
#include <stdio.h>




// Function: send_cmd_to_sensors
// Description: Sends a command string to the sensors via the open serial port.
// Parameters:
//   fd: The file descriptor for the serial port.
//   cmd: The command string to send.
// Return: ERROR struct indicating success or failure.
ERROR send_cmd_to_sensors(int fd, const char *cmd){
    
    if (write(fd, cmd, strlen(cmd)) < 0) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_WRITE_SERIAL};
        return err;
    }

    if (write(fd, "\n", 1) < 0) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_WRITE_SERIAL};
        return err;
    }
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}