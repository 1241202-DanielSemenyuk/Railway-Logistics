#include "login_system.h"
#include "get_user_by_username.h"
#include "../../COMMONS/commons.h"
#include <stdlib.h>


// Function: login_system
// Description: Authenticates a user against the loaded user database.
// Parameters:
//   username: The username to check.
//   password: The password to check.
//   system: Pointer to the central System struct.
// Return: ERROR struct.
ERROR login_system(char* username, char* password, System* system) {
    if (username == NULL || password == NULL) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_INPUT_NULL};
        return err;
    }

    // Iterate through all loaded users to find a match
    User* user = get_user_by_username(system->users, system->num_users, username);
    
    if (user != NULL) {
        // Check if password matches
        if (check_password(password, user)) {

            /* 
             * Decrypt and display password for verification/logging purposes.
             * Note: decrypt_data is expected to decrypt 'user->key' encrypted 'user->password' 
             * and store it in 'decrypted_password'.
             */
            char* decrypted_password = malloc(strlen(user->password) + 1);
            if (decrypted_password) {
                 decrypt_data(user->password, user->key, decrypted_password);
                 printf("Decrypted password: %s -> %s\n", user->password, decrypted_password);
                 free(decrypted_password);
            }
            
            system->current_user = user;
            ERROR success = {DEFAULT_SUCCESS, SUCCESS_MSG_LOGIN};
            return success;
        }
    }

    // If loop finishes without returning, credentials were invalid
    ERROR err = {DEFAULT_ERROR, ERR_MSG_INVALID_CREDENTIALS};
    return err;
}