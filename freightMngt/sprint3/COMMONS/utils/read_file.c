#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "read_file.h"
#include "open_file.h"
#include "../constants.h"

// Function: read_all_lines
// Description: Reads all lines from a file into a dynamically allocated array of strings.
// Parameters:
//   filename: The path to the file.
//   count: Pointer to an integer to store the number of lines read.
// Return: A dynamically allocated array of strings (lines), or NULL on failure.
char** read_all_lines(const char* filename, int* count) {
    FILE* file = open_file(filename, "r");
    if (file == NULL) {
        *count = 0;
        return NULL;
    }

    char** lines = NULL;
    
    char* buffer = (char*)malloc(MAX_LINE_LENGTH * sizeof(char));
    if (buffer == NULL) {
        fclose(file);
        *count = 0;
        return NULL;
    }

    int capacity = 10;
    int n = 0;

    lines = (char**)malloc(capacity * sizeof(char*));
    if (lines == NULL) {
        free(buffer);
        fclose(file);
        *count = 0;
        return NULL;
    }

    while (fgets(buffer, MAX_LINE_LENGTH, file)) {
        buffer[strcspn(buffer, "\n")] = 0; // Remove newline

        if (n >= capacity) {
            capacity *= 2;
            char** temp = (char**)realloc(lines, capacity * sizeof(char*));
            if (temp == NULL) {
                free(buffer);
                free_lines(lines, n);
                fclose(file);
                *count = 0;
                return NULL;
            }
            lines = temp;
        }

        lines[n] = strdup(buffer);
        if (lines[n] == NULL) {
             free(buffer);
             free_lines(lines, n); // Free lines allocated so far
             fclose(file);
             *count = 0;
             return NULL;
        }
        n++;
    }

    free(buffer);
    fclose(file);
    *count = n;
    return lines;
}

void free_lines(char** lines, int count) {
    if (lines == NULL) return;
    for (int i = 0; i < count; i++) {
        free(lines[i]);
    }
    free(lines);
}
