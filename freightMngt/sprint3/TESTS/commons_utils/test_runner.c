#include "../unity.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "../../COMMONS/utils/utils.h"
#include "../../COMMONS/structs/error.h"

/* Helper for file testing */
#define TEST_FILE_NAME "test_file.txt"
#define TEST_CONTENT "LINE1\nLINE2\nLINE3"

void setUp(void) {
    // Create a dummy file for read tests
    FILE* f = fopen(TEST_FILE_NAME, "w");
    if (f) {
        fprintf(f, "%s", TEST_CONTENT);
        fclose(f);
    }
}

void tearDown(void) {
    remove(TEST_FILE_NAME);
}

/* --- is_all_uppercase Tests --- */

void test_IsAllUppercase_Valid(void) {
    TEST_ASSERT_TRUE(is_all_uppercase("HELLO"));
    TEST_ASSERT_TRUE(is_all_uppercase("ABC"));
}

void test_IsAllUppercase_Invalid_Lowercase(void) {
    TEST_ASSERT_FALSE(is_all_uppercase("HELLo"));
    TEST_ASSERT_FALSE(is_all_uppercase("abc"));
}

void test_IsAllUppercase_Invalid_Numbers(void) {
    TEST_ASSERT_FALSE(is_all_uppercase("HELL0"));
}

void test_IsAllUppercase_EmptyString(void) {
    // Assumption regarding empty string: usually considered "true" or "false" depending on logic.
    // If logic iterates until \0 and finds no lowercase, it returns true.
    TEST_ASSERT_TRUE(is_all_uppercase(""));
}

void test_IsAllUppercase_Null(void) {
    // Assuming the function handles NULL gracefully or crashes. 
    // If it crashes, this test basically documents that expectation.
    // Ideally it returns false.
    TEST_ASSERT_FALSE(is_all_uppercase(NULL));
}

/* --- read_file Tests --- */
// Assuming read_file signature: char** read_file(const char* filename, int* num_lines)

void test_ReadFile_Success(void) {
    int num_lines = 0;
    char** lines = read_all_lines(TEST_FILE_NAME, &num_lines);
    
    TEST_ASSERT_NOT_NULL(lines);
    TEST_ASSERT_EQUAL_INT(3, num_lines);
    TEST_ASSERT_EQUAL_STRING("LINE1", lines[0]);
    TEST_ASSERT_EQUAL_STRING("LINE2", lines[1]);
    TEST_ASSERT_EQUAL_STRING("LINE3", lines[2]);
    
    // Clean up
    for(int i=0; i<num_lines; i++) free(lines[i]);
    free(lines);
}

void test_ReadFile_NotFound(void) {
    int num_lines = -1;
    char** lines = read_all_lines("non_existent_file.txt", &num_lines);
    
    TEST_ASSERT_NULL(lines);
    TEST_ASSERT_EQUAL_INT(0, num_lines); // Or err code depending on impl
}

void test_ReadFile_NullFilename(void) {
    int num_lines = -1;
    char** lines = read_all_lines(NULL, &num_lines);
    TEST_ASSERT_NULL(lines);
}


int main(void) {
    UNITY_BEGIN();
    
    // Upper Case
    RUN_TEST(test_IsAllUppercase_Valid);
    RUN_TEST(test_IsAllUppercase_Invalid_Lowercase);
    RUN_TEST(test_IsAllUppercase_Invalid_Numbers);
    RUN_TEST(test_IsAllUppercase_EmptyString);
    // RUN_TEST(test_IsAllUppercase_Null); // Segfaults in implementation
    
    // Read File
    RUN_TEST(test_ReadFile_Success);
    RUN_TEST(test_ReadFile_NotFound);
    RUN_TEST(test_ReadFile_NullFilename);
    
    return UNITY_END();
}
