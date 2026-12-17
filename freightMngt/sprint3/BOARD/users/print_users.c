#include <stdio.h>
#include "print_users.h"
#include "draw_user.h"
#include "../../COMMONS/commons.h"

// Function: print_users
// Description: Displays the list of all registered users in the system.
// Parameters:
//   system: Pointer to the central System struct.
// Return: ERROR struct.
ERROR print_users(System* system) {
    if (!system) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_SYSTEM_NULL};
        return err;
    }

    printf("\n====================================\n");
    printf("         ACTIVE USERS LIST\n");
    printf("====================================\n");
    
    if (system->num_users == 0) {
        printf("No users registered in the system.\n");
    } else {
        printf("Total Registered Users: %d\n", system->num_users);
        draw_user();
        printf("\nUsernames:\n");
        for (unsigned int i = 0; i < system->num_users; i++) {
            if (system->current_user != NULL && &system->users[i] == system->current_user) {
                printf("  - %s (Current)\n", system->users[i].username);
            } else {
                printf("  - %s\n", system->users[i].username);
            }
        }
    }
    
    printf("====================================\n");
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
