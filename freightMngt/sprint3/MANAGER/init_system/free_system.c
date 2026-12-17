#include "free_system.h"
#include <stdlib.h>

// Function: free_system
// Description: Frees all dynamically allocated memory within the System struct.
// Parameters:
//   system: Pointer to the System struct to clean up.
void free_system(System* system) {
    if (!system) return;

    // Free Logs contents and array
    if (system->logs) {
        for (unsigned int i = 0; i < system->num_logs; i++) {
            free(system->logs[i].username);
            free(system->logs[i].action);
            free(system->logs[i].timestamp);
        }
        free(system->logs);
    }

    // Free Users contents and array
    if (system->users) {
        for (unsigned int i = 0; i < system->num_users; i++) {
            free(system->users[i].username);
            free(system->users[i].password);
        }
        free(system->users);
    }

    if (system->tracks) free(system->tracks);
    if (system->trains) free(system->trains);

    // Free Sensor Buffers
    if (system->temp_sensor.buffer.buffer) {
        free(system->temp_sensor.buffer.buffer);
    }
    if (system->hum_sensor.buffer.buffer) {
        free(system->hum_sensor.buffer.buffer);
    }

    // Free Sensor Units
    if (system->temp_sensor.unit) free(system->temp_sensor.unit);
    if (system->hum_sensor.unit) free(system->hum_sensor.unit);
}
