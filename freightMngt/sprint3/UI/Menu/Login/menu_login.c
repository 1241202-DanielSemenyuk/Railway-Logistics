#include "menu_login.h"
#include "../../Input/read_string.h"
#include "../../../MANAGER/log_system/log_action.h"
#include <stdio.h>
#include <stdlib.h>

void run_login_menu(System* system) {
    char *username = NULL;
    char *password = NULL;
    int success = 0;

    while(success != 1){
        printf("\n=== LOGIN MENU ===\n");

        ERROR err_read_user = read_string("Username: ", &username);
        if (err_read_user.error_code != DEFAULT_SUCCESS) {
            printf("Erro ao ler username\n");
            continue;
        }

        ERROR err_read_pass = read_string("Password: ", &password);
        if (err_read_pass.error_code != DEFAULT_SUCCESS) {
            printf("Erro ao ler password\n");
            free(username); // Free username if password read fails
            continue;
        }

        ERROR login_err = login_system(username, password, system);
        success = (login_err.error_code == DEFAULT_SUCCESS) ? 1 : 0;

        if(success != 1){
            printf("Invalid username or password\n");
        }else{
            log_action(system->current_user, &system->logs, &system->num_logs, "User logged in");
        }

        free(username);
        free(password);
    }
}
