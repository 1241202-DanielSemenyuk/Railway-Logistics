#include "railway_manager_system.h"
#include "track_state_to_light_sign.h"
#include "check_if_track_exists.h"
#include "check_if_train_exists.h"
#include "get_track_by_id.h"
#include "../../LIGHTSIGNS/change_track_light.h"
#include <stdio.h>


// Function: manage_track_state
// Description: Updates the state of a track and manages train assignments and light signals.
// Parameters:
//   tracks: Array of tracks.
//   num_tracks: Number of tracks.
//   trains: Array of trains.
//   num_trains: Number of trains.
//   track_id: ID of the track to update.
//   new_state: New state to apply.
//   train_id: ID of the train (if applicable) for OCCUPIED/EMERGENCY states.
// Return: ERROR struct.
ERROR manage_track_state(Track* tracks,unsigned int num_tracks, Train* trains, unsigned int num_trains,unsigned int track_id, TrackState new_state, unsigned int train_id) {
    
    // Check if the track exists
    if (!check_if_track_exists(tracks, num_tracks, track_id)) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_TRACK_NOT_FOUND};
        return err;
    }

    // Find the target track object
    // Find the target track object
    Track* target_track = get_track_by_id(tracks, num_tracks, track_id);

    if (target_track == NULL) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_TRACK_NOT_FOUND};
        return err;
    }

    // If new state implies a train presence (OCCUPIED or EMERGENCY_STOP)
    if (new_state == OCCUPIED || new_state == EMERGENCY_STOP) {
        // Check if the train exists
        if (!check_if_train_exists(trains, num_trains, train_id)) {
            ERROR err = {DEFAULT_ERROR, ERR_MSG_TRAIN_NOT_FOUND};
            return err;
        }

        // Check if train is already assigned to another track
        for (unsigned int i = 0; i < num_tracks; i++) {
            if (tracks[i].train == train_id && tracks[i].identifier != track_id) {
                ERROR err = {DEFAULT_ERROR, ERR_MSG_TRAIN_ASSIGNED};
                return err;
            }
        }

        target_track->train = train_id;
    } else {
        // If state is FREE or otherwise not occupied by train, clear train assignment
        target_track->train = 0;
    }

    // Update state and physical lights
    target_track->state = new_state;

    LightSignal signal = track_state_to_light_sign(new_state);
    change_track_light(signal, track_id);

    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
