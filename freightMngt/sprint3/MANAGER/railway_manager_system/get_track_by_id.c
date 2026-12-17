#include "get_track_by_id.h"
#include <stdio.h>

// Function: get_track_by_id
// Description: Searches for a track with the given ID in the tracks array.
// Parameters:
//   tracks: Array of tracks to search.
//   num_tracks: Number of tracks in the array.
//   id: The ID of the track to find.
// Return: Pointer to the found Track, or NULL if not found.
Track* get_track_by_id(Track* tracks, unsigned int num_tracks, unsigned int id) {
    if (!tracks) return NULL;

    for (unsigned int i = 0; i < num_tracks; i++) {
        if (tracks[i].identifier == id) {
            return &tracks[i];
        }
    }
    return NULL;
}
