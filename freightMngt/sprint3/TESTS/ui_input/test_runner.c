#include "../unity.h"
#include "../../UI/Input/trim.h"
#include <string.h>
#include <stdlib.h>

void setUp(void) {}
void tearDown(void) {}

void test_Trim_Normal(void) {
    char str[] = "  hello  ";
    trim(str);
    TEST_ASSERT_EQUAL_STRING("hello", str);
}

void test_Trim_NoSpaces(void) {
    char str[] = "hello";
    trim(str);
    TEST_ASSERT_EQUAL_STRING("hello", str);
}

void test_Trim_AllSpaces(void) {
    char str[] = "   ";
    trim(str);
    TEST_ASSERT_EQUAL_STRING("", str);
}

void test_Trim_Empty(void) {
    char str[] = "";
    trim(str);
    TEST_ASSERT_EQUAL_STRING("", str);
}

void test_Trim_InnerSpacesPreserved(void) {
    char str[] = "  hello world  ";
    trim(str);
    TEST_ASSERT_EQUAL_STRING("hello world", str);
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_Trim_Normal);
    RUN_TEST(test_Trim_NoSpaces);
    RUN_TEST(test_Trim_AllSpaces);
    RUN_TEST(test_Trim_Empty);
    RUN_TEST(test_Trim_InnerSpacesPreserved);
    return UNITY_END();
}
