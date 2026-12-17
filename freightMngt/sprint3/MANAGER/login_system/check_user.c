#include "check_user.h"

int check_user(char* username, User* user){

    if (username == NULL || user == NULL) {
        return 0;
    }



    if (strcmp(username, user->username) == 0) {
        return 1;
    }


    return 0;
}