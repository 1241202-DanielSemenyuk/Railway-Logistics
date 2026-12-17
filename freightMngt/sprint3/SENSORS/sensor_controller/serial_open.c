#include "serial_open.h"
#include <fcntl.h>
#include <stdio.h>
#include <unistd.h>

/*
 * Opens a serial port device.
 *
 * @param device The path to the device (e.g., "/dev/ttyACM0").
 * @return File descriptor on success, -1 on failure.
 */
int serial_open(const char* device) {
    // O_RDWR: Read/Write access
    // O_NOCTTY: Do not make this device the controlling terminal
    // O_SYNC: Write operations are synchronous
    int fd = open(device, O_RDWR | O_NOCTTY | O_SYNC);

    if (fd < 0) {
        perror("Error opening serial port");
    }

    return fd;
}