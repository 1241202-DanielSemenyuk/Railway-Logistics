#include "serial_configure.h"
#include <termios.h>
#include <unistd.h>
#include <string.h>
#include <stdio.h>

/*
 * Configures the serial port settings.
 *
 * @param fd The file descriptor of the open serial port.
 * @return 0 on success, -1 on failure.
 */
int serial_configure(int fd) {


    if(fd < 0){
        return fd;
    }

    struct termios tty;
    memset(&tty, 0, sizeof tty);

    // Get current attributes
    if (tcgetattr(fd, &tty) != 0) {
        perror("Error tcgetattr");
        return -1;
    }

    // Set baud rate to 9600
    if (cfsetospeed(&tty, B9600) != 0 || cfsetispeed(&tty, B9600) != 0) {
        perror("Error setting baud rate");
        return -1;
    }

    // CFLAG: Control options
    tty.c_cflag = (tty.c_cflag & ~CSIZE) | CS8; // 8-bit characters
    tty.c_cflag |= CLOCAL | CREAD;              // Ignore modem controls, enable reading
    tty.c_cflag &= ~(PARENB | PARODD);          // No parity
    tty.c_cflag &= ~CSTOPB;                     // One stop bit
    tty.c_cflag &= ~CRTSCTS;                    // No hardware flow control

    // LFLAG: Local options (canonical vs raw)
    tty.c_lflag = 0; // Raw mode (no echo, no signals)

    // OFLAG: Output options
    tty.c_oflag = 0; // Raw output

    // IFLAG: Input options
    tty.c_iflag = 0; // Disable software flow control

    // Control characters
    tty.c_cc[VMIN]  = 1; // Read at least 1 character
    tty.c_cc[VTIME] = 1; // Timeout deciseconds

    // Apply attributes
    if (tcsetattr(fd, TCSANOW, &tty) != 0) {
        perror("Error tcsetattr");
        return -1;
    }

    return 0; // Success
}