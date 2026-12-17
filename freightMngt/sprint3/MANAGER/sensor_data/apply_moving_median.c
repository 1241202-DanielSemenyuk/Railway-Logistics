#include "../../COMMONS/commons.h"
#include "update_sensor_unit.h"
#include <stdlib.h>

/**
 * Moving Median Logic:
 * 1. Determine how many elements to process (based on window size).
 * 2. Create a temporary array.
 * 3. Copy ONLY the relevant data (newest items) from the circular buffer to the temp array.
 * 4. Call the assembly 'median' function on the temporary array.
 */

ERROR apply_moving_median(CircularBuffer* cb, unsigned int window_size, int* result) {
    if (!result) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_RESULT_NULL};
        return err;
    }
    
    unsigned int nelem = (unsigned int)cb->nelem;

    if (nelem == 0 || window_size == 0) {
        // If no elements, what is the median? 0?
        *result = 0;
        // Return Success with "Empty" message
        ERROR success = {DEFAULT_SUCCESS, SUCCESS_MSG_EMPTY_BUFFER};
        return success;
    }

    // 1. Determine K (count of elements to use)
    int k = (nelem < window_size) ? nelem : window_size;

    // 2. Allocate temporary array for K elements
    int* temp_vec = (int*) malloc(sizeof(int) * k);
    if (temp_vec == NULL) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_MEDIAN};
        return err;
    }

    // 3. Calculate Start Index
    int idx = (cb->tail + (cb->nelem - k)) % cb->length;

    // 4. Copy data preserving circular logic
    for (int i = 0; i < k; i++) {
        temp_vec[i] = cb->buffer[idx];
        // Advance index circularly
        idx = (idx + 1) % cb->length;
    }

    // 5. Calculate Median (Assembly)
    int median_value = 0;
    
    // Pass 'k' as the length, not 'cb->nelem'
    if (median(temp_vec, k, &median_value) == 0) {
        median_value = temp_vec[0]; 
    }

    free(temp_vec);
    *result = median_value;
    
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}