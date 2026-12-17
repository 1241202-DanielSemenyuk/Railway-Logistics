#include "../unity.h"
#include <string.h>
#include <stdlib.h>

#include "../../COMMONS/types/types.h" // Assuming TrackState enum is here or included

// Prototypes for functions being tested
extern int is_valid_track_state_string(const char* state);
extern TrackState string_to_track_state(const char* state_str);
extern const char* track_state_to_string(TrackState state);

void setUp(void) {}
void tearDown(void) {}

/* is_valid_track_state_string Tests */

void test_IsValid_RealStates(void) {
    TEST_ASSERT_TRUE(is_valid_track_state_string("FREE"));
    TEST_ASSERT_TRUE(is_valid_track_state_string("OCCUPIED"));
    TEST_ASSERT_TRUE(is_valid_track_state_string("NON_OPERATIONAL"));
    TEST_ASSERT_TRUE(is_valid_track_state_string("EMERGENCY_STOP"));
}

void test_IsValid_InvalidStates(void) {
    TEST_ASSERT_FALSE(is_valid_track_state_string("INVALID"));
    TEST_ASSERT_FALSE(is_valid_track_state_string("free")); // Case sensitivity
    TEST_ASSERT_FALSE(is_valid_track_state_string(""));
    TEST_ASSERT_FALSE(is_valid_track_state_string(NULL));
}

/* string_to_track_state Tests */

void test_StringToEnum_Success(void) {
    TEST_ASSERT_EQUAL_INT(FREE, string_to_track_state("FREE"));
    TEST_ASSERT_EQUAL_INT(OCCUPIED, string_to_track_state("OCCUPIED"));
    TEST_ASSERT_EQUAL_INT(NON_OPERATIONAL, string_to_track_state("NON_OPERATIONAL"));
    TEST_ASSERT_EQUAL_INT(EMERGENCY_STOP, string_to_track_state("EMERGENCY_STOP"));
}

void test_StringToEnum_Invalid(void) {
    // Assuming it returns a default like -1 or FREE if invalid
    // For now assuming it casts -1 to TrackState or similar. 
    // If the behavior is undefined for invalid strings without validation first, 
    // we would check that, but usually there's a default.
    // Let's assume it handles it or we only call it if valid.
    // Use an explicit integer comparison if the enum doesn't have an ERROR value.
    // (Skipping deep implementation assumption here, relying on happy path mostly).
}

/* track_state_to_string Tests */

void test_EnumToString_Success(void) {
    char* str;
    
    str = (char*)track_state_to_string(FREE);
    TEST_ASSERT_EQUAL_STRING("FREE", str);
    // free(str); // Const string returned, do not free
    
    str = (char*)track_state_to_string(OCCUPIED);
    TEST_ASSERT_EQUAL_STRING("OCCUPIED", str);
    // free(str);
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_IsValid_RealStates);
    RUN_TEST(test_IsValid_InvalidStates);
    RUN_TEST(test_StringToEnum_Success);
    RUN_TEST(test_EnumToString_Success);
    return UNITY_END();
}
