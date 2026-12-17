#include "store_value_in_sensor.h"
#include "../../COMMONS/commons.h"

// Function: store_value_in_sensor
// Description: Stores a new integer value into the sensor's circular buffer using the assembly enqueue function.
// Parameters:
//   circularBuffer: Pointer to the CircularBuffer structure.
//   value: The integer value to store.
// Return: ERROR struct indicating success or failure.
ERROR store_value_in_sensor(CircularBuffer* circularBuffer, int value){

    if (!circularBuffer) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_BUFFER_NULL};
        return err;
    }
    enqueue_value(circularBuffer->buffer,circularBuffer->length,&circularBuffer->nelem,&circularBuffer->tail,&circularBuffer->head,value);
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}