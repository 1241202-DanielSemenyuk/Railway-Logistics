#ifndef LOG_H
#define LOG_H

typedef struct Log{
    unsigned int identifier;
    char* username;
    char* action;
    char* timestamp;
}Log;

#endif