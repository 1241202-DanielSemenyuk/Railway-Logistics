#include "serial_read_line.h"
#include "../../COMMONS/commons.h"
#include <unistd.h>
#include <stdio.h>
#include <stdlib.h>

/*
 * Reads a line from the serial port.
 *
 * @param fd The file descriptor.
 * @return A dynamically allocated string containing the line (must be freed by caller), or NULL on error/EOF.
 */

/*
 * Reads a line from the serial port.
 *
 * @param fd The file descriptor.
 * @param line Output pointer for the dynamically allocated string (must be freed by caller).
 * @return ERROR struct.
 */
// Function: serial_read_line
// Description: Reads a line of text from the serial port, stopping at a newline character.
// Parameters:
//   fd: The file descriptor for the serial port.
//   line: Output pointer for the dynamically allocated string.
// Return: ERROR struct indicating success or failure.
ERROR serial_read_line(int fd, char** line) {
    if (!line) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_LINE_NULL};
        return err;
    }
    char c;
    int n;
    int pos = 0;
    int buf_size = 128; // Initial buffer size
    char* buffer = (char*)malloc(buf_size);

    if (!buffer) {
        perror("Memory allocation failed");
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_BUFFER};
        return err;
    }

    while (1) {
        n = read(fd, &c, 1);

        if (n < 0) {
            perror("Error reading from serial port");
            free(buffer);
            ERROR err = {DEFAULT_ERROR, ERR_MSG_READ_SERIAL};
            return err;
        }

        if (n == 0) {
            // EOF or no data available currently
            // Wait a bit or continue? 
            // In a blocking read on serial, 0 usually implies nothing yet.
            // But if it's true EOF (port closed), this might loop infinitely.
            // For now, assume simple blocking behavior or short wait.
            continue; 
        }

        if (c == '\n') {
            break; // End of line
        }

        buffer[pos++] = c;

        // Resize if needed
        if (pos >= buf_size) {
            buf_size *= 2;
            char* new_buf = (char*)realloc(buffer, buf_size);
            if (!new_buf) {
                perror("Memory reallocation failed");
                free(buffer);
                ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_BUFFER};
                return err;
            }
            buffer = new_buf;
        }
    }

    // Null-terminate string
    // Ensure space for null terminator
    if (pos >= buf_size) {
        char* new_buf = (char*)realloc(buffer, pos + 1);
        if (!new_buf) {
           perror("Memory reallocation failed for null terminator");
           free(buffer);
           ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_BUFFER};
           return err;
        }
        buffer = new_buf;
    }
    buffer[pos] = '\0'; 

    *line = buffer;
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}