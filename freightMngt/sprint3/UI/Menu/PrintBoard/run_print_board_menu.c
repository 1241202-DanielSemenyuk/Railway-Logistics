#include "run_print_board_menu.h"
#include <stdio.h>
#include <stdlib.h>
#include "../../Input/read_char.h"
#include "../../../BOARD/humidity/print_humidity.h"
#include "../../../BOARD/temperature/print_temperature.h"
#include "../../../BOARD/users/print_users.h"
#include "../../../BOARD/trains/print_trains.h"
#include "../../../BOARD/railtrack/print_railtrack.h"
#include "../../../MANAGER/log_system/log_action.h"
#include "print_tracks_info.h"

// Function: run_print_board_menu
// Description: Displays the Board Menu providing access to various status reports (sensors, users, tracks, trains).
// Parameters:
//   system: Pointer to the central System struct.
void run_print_board_menu(System* system) {
    char option;

    do {
        printf("\n=== BOARD MENU ===\n");
        printf("1 - Humidity Info\n");
        printf("2 - Users Info\n");
        printf("3 - Temperature Info\n");
        printf("4 - Tracks Info\n");
        printf("5 - Trains Info\n");
        printf("0 - Exit\n");

        option = read_char("Select an option: ");

        switch (option) {
            case '1':
                if (system->hum_sensor.filtered_value > 0) {
                    print_humidity(system->hum_sensor.filtered_value, system->hum_sensor.unit);
                    log_action(system->current_user, &system->logs, &system->num_logs, "Viewed humidity info");
                } else {
                    printf("Humidity data not available.\n");
                }
                break;
            case '2':
                print_users(system);
                log_action(system->current_user, &system->logs, &system->num_logs, "Viewed users info");
                break;
            case '3':
                if (system->temp_sensor.filtered_value > 0) {
                    print_temperature(system->temp_sensor.filtered_value, system->temp_sensor.unit);
                    log_action(system->current_user, &system->logs, &system->num_logs, "Viewed temperature info");
                } else {
                    printf("Temperature data not available.\n");
                }
                break;
            case '4':
                if (system->num_tracks > 0) {
                    print_tracks_info(system->tracks, system->num_tracks);
                    log_action(system->current_user, &system->logs, &system->num_logs, "Viewed tracks info");
                } else {
                    printf("No tracks available.\n");
                }
                break;
            case '5':
                if (system->num_trains > 0) {
                    print_trains(system->trains, system->num_trains);
                    log_action(system->current_user, &system->logs, &system->num_logs, "Viewed trains info");
                } else {
                    printf("No trains available.\n");
                }
                break;
            case '0':
                break;
            default:
                printf("Invalid option. Try again.\n");
        }

    } while (option != '0');
}
