#define _POSIX_C_SOURCE 200809L
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../../COMMONS/commons.h"
#include "../login_system/get_user_by_username.h"

// Function: load_user
// Description: Loads user credentials and keys from a file into the system structure.
ERROR load_user(System* system, const char* filename) {
    int count = 0;
    // Read all lines from the file
    char** lines = read_all_lines(filename, &count);
    if (!lines) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_READ_LINES};
        return err;
    }

    // Safety check: Handle empty file
    if (count == 0) {
        system->users = NULL;
        system->num_users = 0;
        free_lines(lines, count);
        ERROR success = {DEFAULT_SUCCESS, OK_MSG};
        return success;
    }

    // Allocate memory for users array based on line count
    system->users = malloc(sizeof(User) * count);
    if (!system->users) {
        free_lines(lines, count);
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_USERS};
        return err;
    }
    
    system->num_users = 0;

    for (int i = 0; i < count; i++) {
        char* line = lines[i];
        if (strlen(line) == 0) continue;

        // Parse line: username;password;key
        char* username = strtok(line, ";");
        char* password = strtok(NULL, ";");
        char* key_str = strtok(NULL, ";");

        if (username && password && key_str) {
            // Check for uniqueness
            int duplicate = 0;
            // Only check against users already added (0 to num_users)
            if (get_user_by_username(system->users, system->num_users, username) != NULL) {
                duplicate = 1;
            }

            if (duplicate) {
                continue;
            }

            // SAFE ALLOCATION (Fixes analyzer warning)
            // 1. Allocate to temporary variables first
            char* temp_username = strdup(username);
            char* temp_password = strdup(password);

            // 2. Validate allocation
            if (!temp_username || !temp_password) {
                // If one failed, free both (free(NULL) is safe)
                free(temp_username); 
                free(temp_password);

                // Clean up all previously loaded users to prevent leaks
                for (unsigned int k = 0; k < system->num_users; k++) {
                    free(system->users[k].username);
                    free(system->users[k].password);
                }
                free(system->users);
                system->users = NULL;
                system->num_users = 0;

                free_lines(lines, count);
                ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_STRINGS};
                return err;
            }

            // 3. Assign to struct (Transfer ownership)
            User* current_user = &system->users[system->num_users];
            current_user->username = temp_username;
            current_user->password = temp_password;
            current_user->key = (char)atoi(key_str); 

            system->num_users++;
        }
    }

    free_lines(lines, count);
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}