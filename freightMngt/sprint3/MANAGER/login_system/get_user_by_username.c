#include "get_user_by_username.h"
#include <string.h>
#include <stdio.h>

// Function: get_user_by_username
// Description: Searches for a user with the given username in the users array.
// Parameters:
//   users: Array of users to search.
//   num_users: Number of users in the array.
//   username: The username to find.
// Return: Pointer to the found User, or NULL if not found.
User* get_user_by_username(User* users, unsigned int num_users, const char* username) {
    if (!users || !username) return NULL;

    for (unsigned int i = 0; i < num_users; i++) {
        if (strcmp(users[i].username, username) == 0) {
            return &users[i];
        }
    }
    return NULL;
}
