#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../../COMMONS/commons.h"
#include "../../COMMONS/structs/track.h"
#include "../railway_manager_system/get_track_by_id.h"
#include "../railway_manager_system/get_train_by_id.h"


// Function: load_tracks
// Description: Loads track data from a file into the system structure, including state and train assignments.
// Parameters:
//   system: Pointer to the central System struct.
//   filename: Path to the file containing track data.
// Return: ERROR struct.
ERROR load_tracks(System* system, const char* filename) {
    int count = 0;
    // Read all lines from the file
    char** lines = read_all_lines(filename, &count);
    if (!lines) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_READ_LINES};
        return err;
    }

    system->tracks = NULL;
    system->num_tracks = 0;

    for (int i = 0; i < count; i++) {
        char* line = lines[i];
        if (strlen(line) == 0) continue;

        // Parse line: id;state;train_id
        char* id_str = strtok(line, ";");
        char* state_str = strtok(NULL, ";");
        char* train_id_str = strtok(NULL, ";");

        if (id_str && state_str && train_id_str) {
            int track_id = atoi(id_str);
            // Validate Track ID
            if (track_id <= 0) {
                 continue;
            }

            // Check for duplicate track IDs
            int track_duplicate = 0;
            if (get_track_by_id(system->tracks, system->num_tracks, (unsigned int)track_id) != NULL) {
                track_duplicate = 1;
            }
            if(track_duplicate){
                continue;
            }

            // Check if state string is valid
            if (!is_valid_track_state_string(state_str)) {
                 continue;
            }

            // Reallocate memory for the new track
            Track* temp_tracks = realloc(system->tracks, (system->num_tracks + 1) * sizeof(Track));
            if (temp_tracks == NULL) {
                free_lines(lines, count);
                ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_TRACKS};
                return err;
            }
            system->tracks = temp_tracks;

            Track* current_track = &system->tracks[system->num_tracks];
            current_track->identifier = (unsigned int)track_id;
            current_track->state = string_to_track_state(state_str);
            unsigned int train_id = (unsigned int)atoi(train_id_str);

            // Validation: Check if train exists if ID > 0
            if (train_id > 0) {
                int train_exists = 0;
                if (get_train_by_id(system->trains, system->num_trains, train_id) != NULL) {
                    train_exists = 1;
                }
                
                if (!train_exists) {
                    current_track->train = 0;
                } else {
                     // Check if state allows train (must be OCCUPIED or EMERGENCY_STOP)
                    if (current_track->state == OCCUPIED || current_track->state == EMERGENCY_STOP) {
                        // Check if train is already assigned to another track
                        int train_assigned = 0;
                        for(unsigned int k=0; k<system->num_tracks; k++){
                            if(system->tracks[k].train == train_id){
                                train_assigned = 1;
                                break;
                            }
                        }

                        if (train_assigned) {
                            current_track->train = 0;
                        } else {
                            current_track->train = train_id;
                        }

                    } else {
                         // If state is not OCCUPIED/EMERGENCY, train should be 0
                         printf("Warning: Track %u is %s but has assigned train %u. clearing train.\n", 
                                current_track->identifier, state_str, train_id);
                         current_track->train = 0;
                    }
                }
            } else {
                current_track->train = 0;
            }

            system->num_tracks++;
        }
    }

    free_lines(lines, count);
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
