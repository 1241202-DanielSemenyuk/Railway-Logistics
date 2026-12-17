#include "connect_arduino.h"
#include "../../COMMONS/commons.h"
#include "serial_open.h"
#include "serial_configure.h"
#include <unistd.h>



// Function: connect_arduino
// Description: Opens a serial connection to the Arduino device and configures it.
// Parameters:
//   device: The path to the device (e.g., /dev/ttyACM0).
//   fd: Pointer to store the file descriptor.
// Return: ERROR struct indicating success or failure.
ERROR connect_arduino(const char* device, int* fd) {
    if (!fd) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_FD_NULL};
        return err;
    }

    *fd = serial_open(device);
    if (*fd < 0) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_CONN_ARDUINO};
        return err;
    }
    serial_configure(*fd);

    sleep(2);

    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}