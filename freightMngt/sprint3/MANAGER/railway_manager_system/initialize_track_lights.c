#include "initialize_track_lights.h"
#include "track_state_to_light_sign.h"
#include "../../LIGHTSIGNS/change_track_light.h"

/**
 * @brief Initializes the track lights based on the loaded track states.
 * 
 * @param system Pointer to the System struct.
 */
ERROR initialize_track_lights(System* system) {
    if (system == NULL || system->tracks == NULL) {
        // Technically this might be valid if no tracks, but system NULL is error.
        if (!system) {
             ERROR err = {DEFAULT_ERROR, ERR_MSG_SYSTEM_NULL};
             return err;
        }
        // If system->tracks is NULL, it just means no tracks to initialize lights for.
        ERROR success = {DEFAULT_SUCCESS, "Success (No tracks)"};
         return success;
    }

    // Iterate through all tracks and set their light signals
    for (unsigned int i = 0; i < system->num_tracks; i++) {
        Track* track = &system->tracks[i];
        LightSignal signal = track_state_to_light_sign(track->state);
        change_track_light(signal, track->identifier);
    }
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
