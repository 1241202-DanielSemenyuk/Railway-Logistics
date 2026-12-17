#include "check_if_train_exists.h"
#include "get_train_by_id.h"
#include <stddef.h>

// Function: check_if_train_exists
// Description: Checks if a train with the given ID exists.
// Parameters:
//   trains: Array of trains.
//   num_trains: Number of trains.
//   train_id: ID to check.
// Return: 1 if exists, 0 otherwise.
int check_if_train_exists(Train* trains, int num_trains, int train_id) {
    return get_train_by_id(trains, num_trains, train_id) != NULL;
}