#include "../unity.h"
#include "../../COMMONS/commons.h"
#include <string.h>
#include <stdlib.h>
#include <stdio.h>

#include "../../COMMONS/structs/log.h"
#include "../../COMMONS/structs/user.h"
#include "../../COMMONS/structs/error.h"

// Includes for functions under test
#include "../../MANAGER/log_system/log_action.h"
#include "../../MANAGER/log_system/create_log.h"
#include "../../MANAGER/log_system/destroy_log.h" 

// Define constants if not included via commons (to be safe or if testing locally)
#ifndef LOG_FILE
#define LOG_FILE "system.log" 
// Note: Real code uses constants.h. We assume the compilation links to it.
// If LOG_FILE is hardcoded in log_action.c, we are fine. 
// If it comes from constants.h, we rely on including it.
#endif

// Globals for test
Log* logs_array = NULL;
unsigned int num_logs = 0;
User test_user;

void setUp(void) {
    logs_array = NULL;
    num_logs = 0;
    
    // Setup test user
    test_user.username = "TEST_USER";
    // test_user.role = 1; // Removed as User struct has no role
    
    // Clean old file and ensure directory exists
    system("mkdir -p FILES");
    remove("FILES/log.txt"); 
    // Ideally we remove *everything* that looks like a log.
}

void tearDown(void) {
    if (logs_array) {
        // Free content of each log if they contain pointers (Log struct usually has char* or char arrays?)
        // Checking existing code: Log usually has char* or fixed array?
        // Let's assume we need to free the array itself at least.
        free(logs_array); 
    }
    num_logs = 0;
}

void test_LogAction_Success(void) {
    ERROR err = log_action(&test_user, &logs_array, &num_logs, "LOGIN");
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(1, num_logs);
    TEST_ASSERT_NOT_NULL(logs_array);
    TEST_ASSERT_EQUAL_STRING("TEST_USER", logs_array[0].username);
    TEST_ASSERT_EQUAL_STRING("LOGIN", logs_array[0].action);
    TEST_ASSERT_EQUAL_INT(1, logs_array[0].identifier);
}

void test_LogAction_Multiple(void) {
    log_action(&test_user, &logs_array, &num_logs, "ACTION1");
    log_action(&test_user, &logs_array, &num_logs, "ACTION2");
    
    TEST_ASSERT_EQUAL_INT(2, num_logs);
    TEST_ASSERT_EQUAL_STRING("ACTION1", logs_array[0].action);
    TEST_ASSERT_EQUAL_STRING("ACTION2", logs_array[1].action);
    TEST_ASSERT_EQUAL_INT(1, logs_array[0].identifier);
    TEST_ASSERT_EQUAL_INT(2, logs_array[1].identifier);
}

void test_LogAction_UnknownUser(void) {
    // Pass NULL as user -> Should be "UNKNOWN"
    ERROR err = log_action(NULL, &logs_array, &num_logs, "LOGOUT");
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_STRING("UNKNOWN", logs_array[0].username);
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_LogAction_Success);
    RUN_TEST(test_LogAction_Multiple);
    RUN_TEST(test_LogAction_UnknownUser);
    return UNITY_END();
}
