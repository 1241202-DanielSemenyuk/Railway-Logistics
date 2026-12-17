#include "../unity.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../../COMMONS/commons.h"
#include "../../COMMONS/structs/system.h"
#include "../../MANAGER/init_system/load_user.h"
#include "../../MANAGER/init_system/load_trains.h"
#include "../../MANAGER/init_system/load_tracks.h"
#include "../../MANAGER/init_system/load_sensors.h"
#include "../../MANAGER/init_system/load_logs.h"

// System Struct Mock
System sys;

void create_temp_file(const char* filename, const char* content) {
    FILE* f = fopen(filename, "w");
    if (f) {
        fprintf(f, "%s", content);
        fclose(f);
    }
}

void delete_temp_file(const char* filename) {
    remove(filename);
}

void setUp(void) {
    // Reset system struct
    memset(&sys, 0, sizeof(System));
}

void tearDown(void) {
    // Free any allocated memory in system (simplified for test)
    if (sys.users) {
        for(unsigned int i=0; i<sys.num_users; i++) {
            free(sys.users[i].username);
            free(sys.users[i].password);
        }
        free(sys.users);
    }
    if (sys.trains) free(sys.trains);
    if (sys.tracks) free(sys.tracks);
    
    // Free sensors (fixed structure)
    if (sys.temp_sensor.buffer.buffer) free(sys.temp_sensor.buffer.buffer);
    if (sys.hum_sensor.buffer.buffer) free(sys.hum_sensor.buffer.buffer);
    // Unit strings are likely static or handled elsewhere, but if malloced in update_sensor_unit:
    // load_sensors doesn't malloc unit string, it's typically set later or static?
    // load_sensors.c DOES NOT set unit/type, it sets buffer and window based on config file.
    // Wait, load_sensors.c logic: parses ID(skipped/implicit?), KEYWORD, NELEM, WINDOW.
    // It does NOT set unit or type enum. Those are usually set in init_system or separate function.
    // Let's verify what load_sensors actually does: 
    // It sets: buffer (malloc), length, window. 
    // It verifies TEMP/HUM keywords exist.
    
    // Delete potential temp files
    delete_temp_file("temp_users.txt");
    delete_temp_file("temp_trains.txt");
    delete_temp_file("temp_tracks.txt");
    delete_temp_file("temp_sensors.txt");
}

/* --- LOAD USER TESTS --- */
void test_LoadUser_Valid(void) {
    create_temp_file("temp_users.txt", "Alice;PASS1;10\nBob;PASS2;20\n");
    
    ERROR err = load_user(&sys, "temp_users.txt");
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(2, sys.num_users);
    TEST_ASSERT_EQUAL_STRING("Alice", sys.users[0].username);
    TEST_ASSERT_EQUAL_INT(10, sys.users[0].key);
    TEST_ASSERT_EQUAL_STRING("Bob", sys.users[1].username);
}

void test_LoadUser_Duplicate(void) {
    // Bob is duplicated
    create_temp_file("temp_users.txt", "Bob;PASS1;10\nBob;PASS2;20\nAlice;PASS3;30");
    
    ERROR err = load_user(&sys, "temp_users.txt");
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(2, sys.num_users); // Only 2 unique users
    TEST_ASSERT_EQUAL_STRING("Bob", sys.users[0].username);
    TEST_ASSERT_EQUAL_STRING("Alice", sys.users[1].username);
}

void test_LoadUser_EmptyFile(void) {
    create_temp_file("temp_users.txt", "");
    ERROR err = load_user(&sys, "temp_users.txt");
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(0, sys.num_users);
}

void test_LoadUser_FileNotFound(void) {
    ERROR err = load_user(&sys, "non_existent.txt");
    TEST_ASSERT_EQUAL_INT(DEFAULT_ERROR, err.error_code);
}

/* --- LOAD TRAINS TESTS --- */
void test_LoadTrains_Valid(void) {
    create_temp_file("temp_trains.txt", "101\n102\n103\n");
    
    ERROR err = load_trains(&sys, "temp_trains.txt");
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(3, sys.num_trains);
    TEST_ASSERT_EQUAL_INT(101, sys.trains[0].identifier);
}

void test_LoadTrains_InvalidAndDuplicate(void) {
    // 101 duplicated, -5 invalid, 0 invalid (assuming logic skips <=0)
    create_temp_file("temp_trains.txt", "101\n101\n-5\n0\n102");
    
    ERROR err = load_trains(&sys, "temp_trains.txt");
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(2, sys.num_trains); // 101 and 102
    TEST_ASSERT_EQUAL_INT(101, sys.trains[0].identifier);
    TEST_ASSERT_EQUAL_INT(102, sys.trains[1].identifier);
}

/* --- LOAD TRACKS TESTS --- */
void test_LoadTracks_Valid(void) {
    // Pre-load required train
    sys.trains = malloc(sizeof(Train));
    sys.trains[0].identifier = 101;
    sys.num_trains = 1;

    // ID;STATE;TRAIN_ID
    // 1;FREE;-1
    // 2;OCCUPIED;101
    create_temp_file("temp_tracks.txt", "1;FREE;-1\n2;OCCUPIED;101\n");
    
    ERROR err = load_tracks(&sys, "temp_tracks.txt");
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    TEST_ASSERT_EQUAL_INT(2, sys.num_tracks);
    TEST_ASSERT_EQUAL_INT(1, sys.tracks[0].identifier);
    TEST_ASSERT_EQUAL_INT(FREE, sys.tracks[0].state);
    
    TEST_ASSERT_EQUAL_INT(2, sys.tracks[1].identifier);
    TEST_ASSERT_EQUAL_INT(OCCUPIED, sys.tracks[1].state);
    TEST_ASSERT_EQUAL_INT(101, sys.tracks[1].train);
}

/* --- LOAD SENSORS TESTS --- */
void test_LoadSensors_Valid(void) {
    // KEYWORD;NELEM;WINDOW
    // TEMP;10;5
    // HUM;20;6
    create_temp_file("temp_sensors.txt", "TEMP;10;5\nHUM;20;6\n");
    
    ERROR err = load_sensors(&sys, "temp_sensors.txt");
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_SUCCESS, err.error_code);
    
    // Check Temp
    TEST_ASSERT_NOT_NULL(sys.temp_sensor.buffer.buffer);
    TEST_ASSERT_EQUAL_INT(10, sys.temp_sensor.buffer.length);
    TEST_ASSERT_EQUAL_INT(5, sys.temp_sensor.window);
    
    // Check Hum
    TEST_ASSERT_NOT_NULL(sys.hum_sensor.buffer.buffer);
    TEST_ASSERT_EQUAL_INT(20, sys.hum_sensor.buffer.length);
    TEST_ASSERT_EQUAL_INT(6, sys.hum_sensor.window);
}

void test_LoadSensors_MissingReq(void) {
    // Missing Humidity
    create_temp_file("temp_sensors.txt", "TEMP;10;5\n");
    
    ERROR err = load_sensors(&sys, "temp_sensors.txt");
    
    TEST_ASSERT_EQUAL_INT(DEFAULT_ERROR, err.error_code);
}

int main(void) {
    UNITY_BEGIN();
    
    // User Tests
    RUN_TEST(test_LoadUser_Valid);
    RUN_TEST(test_LoadUser_Duplicate);
    RUN_TEST(test_LoadUser_EmptyFile);
    RUN_TEST(test_LoadUser_FileNotFound);
    
    // Train Tests
    RUN_TEST(test_LoadTrains_Valid);
    RUN_TEST(test_LoadTrains_InvalidAndDuplicate);
    
    // Track Tests
    RUN_TEST(test_LoadTracks_Valid);
    
    // Sensor Tests
    RUN_TEST(test_LoadSensors_Valid);
    RUN_TEST(test_LoadSensors_MissingReq);
    
    return UNITY_END();
}
