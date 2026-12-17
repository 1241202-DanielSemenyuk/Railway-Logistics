#ifndef TRACK_H
#define TRACK_H

#include "../types/TrackState/TrackState.h"

typedef struct Track{
 
    unsigned int identifier;
    TrackState state;
    unsigned int train;

} Track;

#endif