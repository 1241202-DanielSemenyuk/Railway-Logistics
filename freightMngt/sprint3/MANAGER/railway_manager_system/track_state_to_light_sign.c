#include "track_state_to_light_sign.h"

LightSignal track_state_to_light_sign(TrackState state) {
    if (state == FREE) {
        return LIGHT_GREEN;
    } else if (state == OCCUPIED) {
        return LIGHT_RED;
    } else if (state == NON_OPERATIONAL) {
        return LIGHT_YELLOW;
    } else if (state == EMERGENCY_STOP) {
        return LIGHT_RED_BLINKING;
    }
    return LIGHT_RED;
}