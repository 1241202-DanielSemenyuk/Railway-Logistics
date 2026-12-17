#include "track_state_to_string.h"
#include "TrackState.h"

const char* track_state_to_string(TrackState state) {
    switch (state) {
        case FREE: return STRING_FREE;
        case OCCUPIED: return STRING_OCCUPIED;
        case NON_OPERATIONAL: return STRING_NON_OPERATIONAL;
        case EMERGENCY_STOP: return STRING_EMERGENCY_STOP;
        default: return STRING_UNKNOWN;
    }
}