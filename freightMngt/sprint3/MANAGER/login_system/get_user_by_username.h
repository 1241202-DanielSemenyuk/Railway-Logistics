#ifndef GET_USER_BY_USERNAME_H
#define GET_USER_BY_USERNAME_H

#include "../../COMMONS/structs/user.h"

// Function: get_user_by_username
// Description: Searches for a user with the given username in the users array.
// Parameters:
//   users: Array of users to search.
//   num_users: Number of users in the array.
//   username: The username to find.
// Return: Pointer to the found User, or NULL if not found.
User* get_user_by_username(User* users, unsigned int num_users, const char* username);

#endif
