#include "string_to_track_state.h"
#include <string.h>
#include "TrackState.h"

TrackState string_to_track_state(const char* str) {
    if (strcmp(str, STRING_FREE) == 0) return FREE;
    if (strcmp(str, STRING_OCCUPIED) == 0) return OCCUPIED;
    if (strcmp(str, STRING_NON_OPERATIONAL) == 0) return NON_OPERATIONAL;
    if (strcmp(str, STRING_EMERGENCY_STOP) == 0) return EMERGENCY_STOP;
    return FREE; // Default to FREE if unknown or error
}