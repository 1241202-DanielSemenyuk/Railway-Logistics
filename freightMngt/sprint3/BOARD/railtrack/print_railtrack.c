#include <stdio.h>
#include "print_railtrack.h"
#include "draw_free_railtrack.h"
#include "draw_occupied_railtrack.h"
#include "draw_non_operational_railtrack.h"
#include "draw_emergency_stop_railtrack.h"

// Function: print_railtrack
// Description: Prints the status of a specific rail track to the console.
// Parameters:
//   track: Pointer to the Track struct to display.
void print_railtrack(Track* track) {
    if (!track) return; // Basic safety check

    printf("\n====================================\n");
    printf("        RAIL TRACK STATUS\n");
    printf("====================================\n");

    switch (track->state) {
        case FREE:
            draw_free_railtrack();
            break;
        case OCCUPIED:
            draw_occupied_railtrack();
            printf("\t[INFO] Train #%d is currently on this track.\n", track->train);
            break;
        case NON_OPERATIONAL:
            draw_non_operational_railtrack();
            break;
        case EMERGENCY_STOP:
            draw_emergency_stop_railtrack();
            printf("\t[INFO] Train #%d arriving at track %d.\n", track->train, track->identifier);
            break;
        default:
            printf("Unknown track state.\n");
            break;
    }

    printf("====================================\n");
}
