#include "print_tracks_info.h"
#include "../../../COMMONS/commons.h"
#include <stdio.h>
#include <stdlib.h>
#include "../../../BOARD/railtrack/print_railtrack.h"


ERROR print_tracks_info(Track* tracks, int num_tracks) {
    if (tracks == NULL && num_tracks > 0) {
         ERROR err = {DEFAULT_ERROR, ERR_MSG_INVALID_INPUT};
         return err;
    }
    
    if (num_tracks == 0) {
         printf("No tracks configured in the system.\n");
         ERROR success = {DEFAULT_SUCCESS, OK_MSG};
         return success;
    }

    printf("\n------------------------------------------------------------\n");
    printf("                     RAIL TRACKS STATUS                     \n");
    printf("------------------------------------------------------------\n");
    for (int i = 0; i < num_tracks; i++) {    
        print_railtrack(&tracks[i]);
    }
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}