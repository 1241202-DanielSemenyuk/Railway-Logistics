
#ifndef TRACK_STATE_H
#define TRACK_STATE_H

typedef enum{
    FREE,
    OCCUPIED,
    NON_OPERATIONAL,
    EMERGENCY_STOP
} TrackState;

#define STRING_FREE "FREE"
#define STRING_OCCUPIED "OCCUPIED"
#define STRING_NON_OPERATIONAL "NON_OPERATIONAL"
#define STRING_EMERGENCY_STOP "EMERGENCY_STOP"
#define STRING_UNKNOWN "UNKNOWN"

#include "is_valid_track_state_string.h"
#include "string_to_track_state.h"
#include "track_state_to_string.h"

#endif
