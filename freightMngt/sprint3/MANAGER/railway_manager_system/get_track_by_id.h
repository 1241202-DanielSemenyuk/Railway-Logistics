#ifndef GET_TRACK_BY_ID_H
#define GET_TRACK_BY_ID_H

#include "../../COMMONS/structs/track.h"

// Function: get_track_by_id
// Description: Searches for a track with the given ID in the tracks array.
// Parameters:
//   tracks: Array of tracks to search.
//   num_tracks: Number of tracks in the array.
//   id: The ID of the track to find.
// Return: Pointer to the found Track, or NULL if not found.
Track* get_track_by_id(Track* tracks, unsigned int num_tracks, unsigned int id);

#endif
