#include <stdio.h>
#include "print_humidity.h"
#include "../../COMMONS/commons.h"
#include "draw_dry_environment.h"
#include "draw_normal_environment.h"
#include "draw_humid_environment.h"

#define LOW_HUM 30
#define HIGH_HUM 60

// Function: print_humidity
// Description: Displays the current humidity and renders the appropriate environment visual.
// Parameters:
//   humidity: The humidity value.
//   unit: The unit string (e.g., "%"). Defaults to "%" if NULL.
// Return: ERROR struct.
ERROR print_humidity(int humidity, const char* unit) {
    printf("\n====================================\n");
    printf("        HUMIDITY REPORT\n");
    printf("====================================\n");
    printf("Humidity value: %d %s\n", humidity, unit ? unit : "%");

    if (humidity < LOW_HUM) {
        draw_dry_environment();
    }
    else if (humidity <= HIGH_HUM) {
        draw_normal_environment();
    }
    else {
        draw_humid_environment();
    }

    printf("====================================\n");
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}