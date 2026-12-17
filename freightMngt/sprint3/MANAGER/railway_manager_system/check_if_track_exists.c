#include "check_if_track_exists.h"
#include "get_track_by_id.h"
#include <stddef.h>

// Function: check_if_track_exists
// Description: Checks if a track with the given ID exists.
// Parameters:
//   tracks: Array of tracks.
//   num_tracks: Number of tracks.
//   track_id: ID to check.
// Return: 1 if exists, 0 otherwise.
int check_if_track_exists(Track* tracks, int num_tracks, int track_id) {
    return get_track_by_id(tracks, num_tracks, track_id) != NULL;
}