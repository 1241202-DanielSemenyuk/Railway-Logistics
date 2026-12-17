#include "../unity.h"
#include "../../COMMONS/commons.h"
#include "../../MANAGER/sensor_data/apply_moving_median.h"
#include "../../COMMONS/structs/circular_buffer.h"
#include <stdlib.h>

/* Defines for testing */
#define BUFFER_LEN 10

/* Global setup variables */
CircularBuffer cb;
int buffer_storage[BUFFER_LEN];

void setUp(void) {
    cb.buffer = buffer_storage;
    cb.length = BUFFER_LEN;
    cb.nelem = 0;
    cb.head = 0;
    cb.tail = 0;
    
    // Clear buffer
    for(int i=0; i<BUFFER_LEN; i++) {
        buffer_storage[i] = 0;
    }
}

void tearDown(void) {
    // Nothing to clean up (static memory)
}

/* Helper to fill buffer */
void fill_buffer(int* values, int count) {
    for(int i=0; i<count; i++) {
        cb.buffer[cb.head] = values[i];
        cb.head = (cb.head + 1) % cb.length;
        if (cb.nelem < cb.length) {
            cb.nelem++;
        } else {
            cb.tail = (cb.tail + 1) % cb.length;
        }
    }
}

/* Test Cases */

void test_Median_OddWindow_Success(void) {
    int values[] = {10, 50, 30, 20, 40}; // Sorted: 10, 20, 30, 40, 50 -> Median 30
    fill_buffer(values, 5);
    
    int result = 0;
    ERROR err = apply_moving_median(&cb, 5, &result);
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(30, result);
}

void test_Median_EvenWindow_Success(void) {
    // Note: Depends on how standard integer median is implemented in asm. 
    // Usually average of two middle, or one of them. 
    // Assuming standard integer average: {10, 20, 30, 40} -> (20+30)/2 = 25
    int values[] = {10, 40, 30, 20}; 
    fill_buffer(values, 4);
    
    int result = 0;
    ERROR err = apply_moving_median(&cb, 4, &result);
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    // Adjust expectation based on implementation behavior if needed
    TEST_ASSERT_INT_WITHIN(1, 25, result); 
}

void test_WindowLargerThanBuffer_UsesAllElements(void) {
    int values[] = {10, 20, 30};
    fill_buffer(values, 3);
    
    int result = 0;
    // Window 10 > 3 existing elements
    ERROR err = apply_moving_median(&cb, 10, &result);
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(20, result);
}

void test_WindowZero_ReturnsSuccessZero(void) {
    int values[] = {10, 20, 30};
    fill_buffer(values, 3);
    
    int result = -1;
    ERROR err = apply_moving_median(&cb, 0, &result);
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(0, result);
}

void test_EmptyBuffer_ReturnsSuccessZero(void) {
    int result = -1;
    ERROR err = apply_moving_median(&cb, 5, &result);
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(0, result);
}

void test_NullResultPtr_ReturnsError(void) {
    int values[] = {10};
    fill_buffer(values, 1);
    
    ERROR err = apply_moving_median(&cb, 5, NULL);
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_ERROR, err.error_code);
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_Median_OddWindow_Success);
    RUN_TEST(test_Median_EvenWindow_Success);
    RUN_TEST(test_WindowLargerThanBuffer_UsesAllElements);
    RUN_TEST(test_WindowZero_ReturnsSuccessZero);
    RUN_TEST(test_EmptyBuffer_ReturnsSuccessZero);
    RUN_TEST(test_NullResultPtr_ReturnsError);
    return UNITY_END();
}
