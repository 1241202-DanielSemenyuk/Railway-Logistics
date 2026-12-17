#include "run_main_menu.h"
#include <stdio.h>
#include <stdlib.h>
#include "../../Input/read_char.h"
#include "../../../MANAGER/sensor_data/get_sensor_data.h"
#include "../../../MANAGER/sensor_data/get_sensor_data.h"
#include "../PrintBoard/run_print_board_menu.h"
#include "../../../MANAGER/log_system/log_action.h"
#include "../../../MANAGER/log_system/write_filtered_logs.h"
#include "../../Input/read_string.h"
#include "../ManageRailway/manage_railway_track_menu.h"

#define MAX_ACTION_LENGTH 124


// Function: run_main_menu
// Description: Displays and handles the main menu of the application.
// Parameters:
//   system: Pointer to the central System struct.
void run_main_menu(System* system) {
    char option;

    do {
        printf("\n=== MAIN MENU ===\n");
        printf("1 - USAC13 - Get Sensors Data\n");
        printf("2 - Print Board\n");
        printf("3 - Filter logs by username\n");
        printf("4 - Manage Railway Track\n");
        printf("0 - Exit\n");

        option = read_char("Select an option: ");
 
        switch (option) {
            case '1':
                // Get sensor data and log result
                if(get_sensor_data(system).error_code != DEFAULT_SUCCESS){
                    log_action(system->current_user, &system->logs, &system->num_logs, "Failed to get sensor data");
                    printf("%s\n", ERR_MSG_GET_SENSORS);
                }else{
                    log_action(system->current_user, &system->logs, &system->num_logs, "Successfully retrieved sensor data");
                    printf("Sensors data saved successfully.\n");
                }
                break;
            case '2':
                log_action(system->current_user, &system->logs, &system->num_logs, "Viewed system status board");
                run_print_board_menu(system);
                break;
            case '3':
                printf("3 - Filter logs by user\n");

                char* username = NULL;
                ERROR err_read = read_string("Username you want to filter: ", &username);
                if (err_read.error_code != DEFAULT_SUCCESS) {
                    printf("%s\n", ERR_MSG_READ_USERNAME);
                    break;
                }
                
                // Allocate action string
                char* action = malloc(MAX_ACTION_LENGTH * sizeof(char));

                if (!action) {
                    printf("%s\n", ERR_MSG_MALLOC_ACTION);
                    free(username);
                    break;
                }
                
                sprintf(action,"Filtered logs by user %s", username);
                
                log_action(system->current_user, &system->logs, &system->num_logs, action);
                
                char* out_path = NULL;

                if (write_filtered_logs(system, username, &out_path).error_code == DEFAULT_SUCCESS) {
                    if (out_path) {
                        printf("Filtered output saved to: %s\n", out_path);
                    } else {
                        printf("No logs found to write.\n");
                    }
                }else{
                    printf("%s\n", ERR_MSG_FILTER_LOGS);
                }
                
                free(action);
                free(username);
                if(out_path) free(out_path);

                break;
            case '4':
                run_manage_railway_track_menu(system);
                break;
            case '0':
                log_action(system->current_user, &system->logs, &system->num_logs, "User exited the application");
                printf("Exiting program.\n");
                break;
            default:
                printf("\n%c\n", option); // Changed %d to %c for char display clarity, though %d matches ASCII code
                printf("Invalid option. Try again.\n");
        }

    } while (option != '0');
}