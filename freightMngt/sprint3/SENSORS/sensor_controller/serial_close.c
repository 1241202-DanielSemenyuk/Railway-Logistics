#include "serial_close.h"
#include <unistd.h>

/*
 * Closes the serial port.
 *
 * @param fd The file descriptor to close.
 */
void serial_close(int fd){
    close(fd);
}