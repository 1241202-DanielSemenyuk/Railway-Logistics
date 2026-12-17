#include "get_train_by_id.h"
#include <stdio.h>

// Function: get_train_by_id
// Description: Searches for a train with the given ID in the trains array.
// Parameters:
//   trains: Array of trains to search.
//   num_trains: Number of trains in the array.
//   id: The ID of the train to find.
// Return: Pointer to the found Train, or NULL if not found.
Train* get_train_by_id(Train* trains, unsigned int num_trains, unsigned int id) {
    if (!trains) return NULL;

    for (unsigned int i = 0; i < num_trains; i++) {
        if (trains[i].identifier == id) {
            return &trains[i];
        }
    }
    return NULL;
}
