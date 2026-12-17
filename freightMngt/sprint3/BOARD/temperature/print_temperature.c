#include <stdio.h>
#include "print_temperature.h"
#include "../../COMMONS/commons.h"
#include "draw_mild_environment.h"
#include "draw_hot_environment.h"
#include "draw_cold_environment.h"

#define COLD_TEMP 10
#define HOT_TEMP 25

// Function: print_temperature
// Description: Displays the current temperature and renders the appropriate environment visual.
// Parameters:
//   temperature: The temperature value.
//   unit: The unit string (e.g., "C"). Defaults to "C" if NULL.
// Return: ERROR struct.
ERROR print_temperature(int temperature, const char* unit) {
    if (!unit) {
        // Optional: Handle NULL unit explicitly if needed, currently defaults to "C" in printf
    }

    printf("\n====================================\n");
    printf("        TEMPERATURE REPORT\n");
    printf("====================================\n");
    printf("Temperature value: %d %s\n", temperature, unit ? unit : "C");

    if (temperature < COLD_TEMP) {
        draw_cold_environment();
    }
    else if (temperature <= HOT_TEMP) {
        draw_mild_environment();
    }
    else {
        draw_hot_environment();
    }

    printf("====================================\n");
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
