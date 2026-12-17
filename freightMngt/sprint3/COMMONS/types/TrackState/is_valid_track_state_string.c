#include <string.h>
#include <stdlib.h>
#include "TrackState.h"

int is_valid_track_state_string(const char* str) {
    if (str == NULL) return 0;
    if (strcmp(str, STRING_FREE) == 0) return 1;
    if (strcmp(str, STRING_OCCUPIED) == 0) return 1;
    if (strcmp(str, STRING_NON_OPERATIONAL) == 0) return 1;
    if (strcmp(str, STRING_EMERGENCY_STOP) == 0) return 1;
    return 0;
}