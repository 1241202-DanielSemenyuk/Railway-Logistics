#include <stdio.h>
#include "print_trains.h"
#include "draw_train.h"
#include "../../COMMONS/commons.h"

// Function: print_trains
// Description: Displays the list of active trains in the system.
// Parameters:
//   trains: Pointer to the array of trains.
//   num_trains: The number of trains in the array.
// Return: ERROR struct.
ERROR print_trains(Train* trains, int num_trains) {
    if (!trains && num_trains > 0) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_TRAINS_NULL};
        return err;
    }

    printf("\n====================================\n");
    printf("        TRAINS STATUS\n");
    printf("====================================\n");
    
    if (num_trains == 0) {
        printf("No active trains in the system.\n");
    } else {
        printf("Active Trains Count: %d\n", num_trains);
        draw_train();
        printf("\nDetailed List:\n");
        for (int i = 0; i < num_trains; i++) {
            printf("  - Train ID: %u\n", trains[i].identifier);
        }
    }
    
    printf("====================================\n");
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
