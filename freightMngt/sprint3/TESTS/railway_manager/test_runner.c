#include "../unity.h"
#include <string.h>
#include <stdlib.h>

#include "../../COMMONS/structs/track.h"
#include "../../COMMONS/structs/train.h"
#include "../../MANAGER/railway_manager_system/railway_manager_system.h" // Includes all sub-headers likely

// Prototypes if not included
extern Track* get_track_by_id(Track* tracks, int num_tracks, unsigned int id);
extern Train* get_train_by_id(Train* trains, int num_trains, unsigned int id);
extern int check_if_track_exists(Track* tracks, int num_tracks, unsigned int id);
extern int check_if_train_exists(Train* trains, int num_trains, unsigned int id);

#define NUM_TRACKS 3
#define NUM_TRAINS 2

Track tracks[NUM_TRACKS];
Train trains[NUM_TRAINS];

void setUp(void) {
    // Setup Tracks
    tracks[0].identifier = 1;
    // Other fields if necessary...
    tracks[1].identifier = 2;
    tracks[2].identifier = 3;

    // Setup Trains
    trains[0].identifier = 101;
    trains[1].identifier = 102;
}

void tearDown(void) {}

/* Track Tests */
void test_GetTrack_Found(void) {
    Track* t = get_track_by_id(tracks, NUM_TRACKS, 1);
    TEST_ASSERT_NOT_NULL(t);
    TEST_ASSERT_EQUAL_INT(1, t->identifier);
}

void test_GetTrack_NotFound(void) {
    Track* t = get_track_by_id(tracks, NUM_TRACKS, 99);
    TEST_ASSERT_NULL(t);
}

void test_CheckTrackExists_True(void) {
    TEST_ASSERT_TRUE(check_if_track_exists(tracks, NUM_TRACKS, 2));
}

void test_CheckTrackExists_False(void) {
    TEST_ASSERT_FALSE(check_if_track_exists(tracks, NUM_TRACKS, 99));
}

/* Train Tests */
void test_GetTrain_Found(void) {
    Train* t = get_train_by_id(trains, NUM_TRAINS, 101);
    TEST_ASSERT_NOT_NULL(t);
    TEST_ASSERT_EQUAL_INT(101, t->identifier);
}

void test_GetTrain_NotFound(void) {
    Train* t = get_train_by_id(trains, NUM_TRAINS, 999);
    TEST_ASSERT_NULL(t);
}

void test_CheckTrainExists_True(void) {
    TEST_ASSERT_TRUE(check_if_train_exists(trains, NUM_TRAINS, 102));
}

void test_CheckTrainExists_False(void) {
    TEST_ASSERT_FALSE(check_if_train_exists(trains, NUM_TRAINS, 999));
}

int main(void) {
    UNITY_BEGIN();
    RUN_TEST(test_GetTrack_Found);
    RUN_TEST(test_GetTrack_NotFound);
    RUN_TEST(test_CheckTrackExists_True);
    RUN_TEST(test_CheckTrackExists_False);
    
    RUN_TEST(test_GetTrain_Found);
    RUN_TEST(test_GetTrain_NotFound);
    RUN_TEST(test_CheckTrainExists_True);
    RUN_TEST(test_CheckTrainExists_False);
    return UNITY_END();
}
