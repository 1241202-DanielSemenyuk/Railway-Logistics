#include "../../SENSORS/request_sensor_data.h"
#include "../../COMMONS/commons.h"
#include "save_data.h"
#include <stdlib.h>

#define CMD "GTH"


// Function: get_sensor_data
// Description: Orchestrates requesting sensor data from Arduino and saving it to the system.
// Parameters:
//   system: Pointer to the central System struct.
// Return: ERROR struct indicating success or failure.
ERROR get_sensor_data(System* system){

    char* response = NULL;

    if (request_sensor_data(&response,CMD).error_code != DEFAULT_SUCCESS) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_REQUEST_FAILED};
        return err;
    }

    ERROR save_err = save_data(system,response);
    free(response);
    return save_err;
}