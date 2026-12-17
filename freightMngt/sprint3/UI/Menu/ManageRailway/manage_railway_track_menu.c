#include "manage_railway_track_menu.h"
#include "../../../MANAGER/railway_manager_system/check_if_track_exists.h"
#include "../../../MANAGER/railway_manager_system/check_if_train_exists.h"
#include <stdio.h>
#include <stdlib.h>
#include "../../Input/read_unsigned_int.h"
#include "../../Input/read_string.h"
#include "../../Input/read_char.h"
#include "../../../MANAGER/railway_manager_system/railway_manager_system.h"
#include "../../../MANAGER/railway_manager_system/get_track_by_id.h"
#include "../../../MANAGER/log_system/log_action.h"
#include "../../../COMMONS/types/TrackState/track_state_to_string.h"
#include "../../../BOARD/railtrack/print_railtrack.h"


#define ACTION_SIZE 128

// Function: run_manage_railway_track_menu
// Description: Runs the menu for managing railway track states.
// Parameters:
//   system: Pointer to the central System struct.
void run_manage_railway_track_menu(System* system) {

    while (1) {
        printf("\n=== MANAGE RAILWAY TRACK ===\n");
        
        unsigned int track_id = 0;
        ERROR err_track = read_unsigned_int("Enter Track ID: ", &track_id);
        if (err_track.error_code != DEFAULT_SUCCESS) {
             printf("%s\n", ERR_MSG_READ_TRACK_ID);
             continue;
        }
        
        // Validate Track Existence
        if (!check_if_track_exists(system->tracks, system->num_tracks, track_id)) {
            printf("Error: Track %d does not exist.\n", track_id);
            continue; 
        }

        printf("Select New State:\n");
        printf("1 - FREE\n");
        printf("2 - OCCUPIED\n");
        printf("3 - NON OPERATIONAL\n");
        printf("4 - EMERGENCY STOP\n");
        
        char choice = read_char("Option: ");

        TrackState new_state;

        switch (choice) {
            case '1': new_state = FREE; break;
            case '2': new_state = OCCUPIED; break;
            case '3': new_state = NON_OPERATIONAL; break;
            case '4': new_state = EMERGENCY_STOP; break;
            default:
                printf("%s\n", ERR_MSG_INVALID_OPTION);
                continue;
        }

        unsigned int train_id = 0;
        if (new_state == OCCUPIED || new_state == EMERGENCY_STOP) {
            ERROR err_train = read_unsigned_int("Enter Train ID: ", &train_id);
            if (err_train.error_code != DEFAULT_SUCCESS) {
                 printf("%s\n", ERR_MSG_READ_TRAIN_ID);
                 continue;
            }
            
            if (!check_if_train_exists(system->trains, system->num_trains, train_id)) {
                printf("Error: Train %d does not exist.\n", train_id);
                continue;
            }
        }

        // Call Manager to update state
        // Note: Casting IDs to int to match manager signature 
        ERROR manage_err = manage_track_state(system->tracks, system->num_tracks, system->trains, system->num_trains, (int)track_id, new_state, (int)train_id);
        
        if (manage_err.error_code == DEFAULT_SUCCESS) {
            printf("Track %d state updated successfully.\n", track_id);
            
            // Log the action
            char* action = (char*)malloc(sizeof(char) * ACTION_SIZE);
            const char* state_str = track_state_to_string(new_state);
            
            if (state_str && action) {
                snprintf(action, ACTION_SIZE, "Changed Track %u state to %s", track_id, state_str);
                
                log_action(system->current_user, &system->logs, &system->num_logs, action);
                
                free(action);

                // Print updated board for the affected track
                Track* target_track = get_track_by_id(system->tracks, system->num_tracks, track_id);
                if (target_track) print_railtrack(target_track);

            } else {
                if (!action) printf("%s\n", ERR_MSG_MALLOC_ACTION);
                if (action) free(action); 
            }
        } else {
            printf("Error: %s\n", manage_err.message);
        }

        return;
    }
    
}