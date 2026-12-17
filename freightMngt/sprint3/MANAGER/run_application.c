#include "run_application.h"
#include "init_system/free_system.h"
#include <string.h>
#include <stdlib.h>
#include "init_system/init_system.h"
#include "../UI/Menu/Login/menu_login.h"
#include "../UI/Menu/Main/run_main_menu.h"

// Function: run_application
// Description: Main entry point for the application logic. Initializes system, runs menus, and handles cleanup.
// Return: ERROR struct.
ERROR run_application(void){

    System system; //System configuration variable
    memset(&system, 0, sizeof(System));

    ERROR err = init_system(&system);
    if (err.error_code != DEFAULT_SUCCESS) {
        free_system(&system);
        exit(1);
    }


    run_login_menu(&system);
    run_main_menu(&system);

    free_system(&system);
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}