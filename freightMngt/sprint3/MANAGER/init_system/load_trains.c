#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../../COMMONS/commons.h"
#include "../railway_manager_system/get_train_by_id.h"



// Function: load_trains
// Description: Loads train data from a file into the system structure.
// Parameters:
//   system: Pointer to the central System struct.
//   filename: Path to the file containing train data.
// Return: ERROR struct.
ERROR load_trains(System* system, const char* filename) {
    int count = 0;
    // Read all lines from the file
    char** lines = read_all_lines(filename, &count);
    if (!lines) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_READ_LINES};
        return err;
    }

    system->trains = NULL;
    system->num_trains = 0;

    for (int i = 0; i < count; i++) {
        char* line = lines[i];
        if (strlen(line) == 0) continue;

        int id = atoi(line);
        if (id <= 0) {
            continue;
        }

        // Check for duplicates
        int duplicate = 0;
        if (get_train_by_id(system->trains, system->num_trains, (unsigned int)id) != NULL) {
            duplicate = 1;
        }

        if (duplicate) {
            continue;
        }

        // Reallocate memory for the new train
        Train* temp_trains = realloc(system->trains, (system->num_trains + 1) * sizeof(Train));
        if (temp_trains == NULL) {
            free_lines(lines, count);
            ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_TRAINS};
            return err;
        }
        system->trains = temp_trains;

        system->trains[system->num_trains].identifier = (unsigned int)id;
        system->num_trains++;
    }

    free_lines(lines, count);
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
