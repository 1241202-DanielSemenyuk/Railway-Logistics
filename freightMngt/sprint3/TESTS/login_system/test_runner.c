#include "../unity.h"
#include <string.h>
#include <stdlib.h>

/* Mock User Struct and Includes */
#include "../../COMMONS/structs/user.h" // Assuming User struct is here
#include "../../MANAGER/login_system/check_user.h"
#include "../../MANAGER/login_system/get_user_by_username.h"
extern int check_password(char* password, User* user);

#define NUM_USERS 3
User users[NUM_USERS];

void setUp(void) {
    // Setup dummy users
    // Assuming User struct has at least: char username[50]; char password[50]; int role; 
    // Adjust fields based on actual definition if needed, but usually these are standard.
    users[0].username = "ADMIN";
    users[0].password = "ADMIN123";

    users[1].username = "USER1";
    users[1].password = "PASS1";

    users[2].username = "TESTER";
    users[2].password = "12345";
}

void tearDown(void) {}

/* get_user_by_username Tests */

void test_GetUser_Found(void) {
    User* u = get_user_by_username(users, NUM_USERS, "USER1");
    TEST_ASSERT_NOT_NULL(u);
    TEST_ASSERT_EQUAL_STRING("USER1", u->username);
}

void test_GetUser_NotFound(void) {
    User* u = get_user_by_username(users, NUM_USERS, "UNKNOWN");
    TEST_ASSERT_NULL(u);
}

void test_GetUser_CaseSensitivity(void) {
    // Assuming strict case sensitivity based on typical C strcmp
    User* u = get_user_by_username(users, NUM_USERS, "user1");
    TEST_ASSERT_NULL(u); 
}

void test_GetUser_NullInputs(void) {
    TEST_ASSERT_NULL(get_user_by_username(NULL, NUM_USERS, "USER1"));
    TEST_ASSERT_NULL(get_user_by_username(users, NUM_USERS, NULL));
}

/* check_user Tests */
// Based on file read: verification is typically username matching or password checking?
// The viewed file `check_user.c` ONLY compared usernames.
// If that's the intention (verification that the user object matches the username provided), we test that.

void test_CheckUser_Match(void) {
    int res = check_user("ADMIN", &users[0]);
    TEST_ASSERT_EQUAL_INT(1, res);
}

void test_CheckUser_Mismatch(void) {
    int res = check_user("OTHER", &users[0]);
    TEST_ASSERT_EQUAL_INT(0, res); // Expect 0 for mismatch
}

void test_CheckUser_Null(void) {
    TEST_ASSERT_EQUAL_INT(0, check_user(NULL, &users[0]));
    TEST_ASSERT_EQUAL_INT(0, check_user("ADMIN", NULL));
}

void test_CheckPassword_Success(void) {
    // Setup a user with known credentials
    // Plain password "ABC", key 1 -> Encrypted "BCD"
    User u;
    u.username = "U1";
    u.password = "BCD"; // Encrypted version
    u.key = 1;

    // Test with correct plain password "ABC"
    // check_password encrypts "ABC" with key 1 -> "BCD", matches u.password "BCD"
    int result = check_password("ABC", &u);
    TEST_ASSERT_EQUAL_INT(1, result);
}

void test_CheckPassword_Fail_WrongPassword(void) {
    // Setup a user with known credentials
    // Plain "ABC", Key 1 -> Enc "BCD"
    User u;
    u.username = "U1";
    u.password = "BCD";
    u.key = 1;

    // Test with incorrect plain password "ABD" -> Enc "BCE" != "BCD"
    int result = check_password("ABD", &u);
    TEST_ASSERT_EQUAL_INT(0, result);
}

void test_CheckPassword_Fail_Null(void) {
    User u;
    u.password = "PASS"; 
    u.key = 1;
    
    TEST_ASSERT_EQUAL_INT(0, check_password(NULL, &u));
    TEST_ASSERT_EQUAL_INT(0, check_password("PASS", NULL));
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_GetUser_Found);
    RUN_TEST(test_GetUser_NotFound);
    
    // Check Password Tests
    RUN_TEST(test_CheckPassword_Success);
    RUN_TEST(test_CheckPassword_Fail_WrongPassword);
    RUN_TEST(test_CheckPassword_Fail_Null);
    RUN_TEST(test_GetUser_CaseSensitivity);
    RUN_TEST(test_GetUser_NullInputs);
    RUN_TEST(test_CheckUser_Match);
    RUN_TEST(test_CheckUser_Mismatch);
    RUN_TEST(test_CheckUser_Null);
    return UNITY_END();
}
