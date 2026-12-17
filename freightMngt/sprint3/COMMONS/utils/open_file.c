#include <stdio.h>
#include <stdlib.h>
#include "open_file.h"

// Function: open_file
// Description: Opens a file with the specified mode.
// Parameters:
//   filename: The path to the file.
//   mode: The file access mode (e.g., "r", "w").
// Return: Pointer to the open FILE, or NULL on failure.
FILE* open_file(const char* filename, const char* mode){
    if (filename == NULL) {
        printf("Error: Filename is NULL.\n");
        return NULL;
    }

    FILE* file = fopen(filename, mode);
    if (file == NULL) {
        printf("Error: Could not open file %s.\n", filename);
        return NULL;
    }
    return file;
}