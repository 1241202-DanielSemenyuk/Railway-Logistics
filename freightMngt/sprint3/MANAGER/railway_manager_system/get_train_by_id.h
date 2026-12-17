#ifndef GET_TRAIN_BY_ID_H
#define GET_TRAIN_BY_ID_H

#include "../../COMMONS/structs/train.h"

// Function: get_train_by_id
// Description: Searches for a train with the given ID in the trains array.
// Parameters:
//   trains: Array of trains to search.
//   num_trains: Number of trains in the array.
//   id: The ID of the train to find.
// Return: Pointer to the found Train, or NULL if not found.
Train* get_train_by_id(Train* trains, unsigned int num_trains, unsigned int id);

#endif
