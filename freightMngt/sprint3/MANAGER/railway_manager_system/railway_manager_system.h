#ifndef RAILWAY_MANAGER_SYSTEM_H
#define RAILWAY_MANAGER_SYSTEM_H

#include "../../COMMONS/structs/track.h"
#include "../../COMMONS/structs/train.h"
#include "../../COMMONS/types/TrackState/TrackState.h"
#include "../../COMMONS/types/lights/lights.h"

#include "../../COMMONS/commons.h"

    ERROR manage_track_state(Track* tracks, unsigned int num_tracks, Train* trains, unsigned int num_trains, unsigned int track_id, TrackState new_state, unsigned int train_id);

#endif
