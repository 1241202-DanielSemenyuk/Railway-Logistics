#define _POSIX_C_SOURCE 200809L
#include "load_logs.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../../UI/Input/trim.h"
#include "../../COMMONS/commons.h"



// Function: load_logs
// Description: Loads existing log entries from a file into the system structure.
// Parameters:
//   system: Pointer to the central System struct.
//   filename: Path to the log file.
// Return: ERROR struct.
ERROR load_logs(System* system, const char* filename) {
    if (!system) {
        ERROR err = {DEFAULT_ERROR, ERR_MSG_SYSTEM_NULL};
        return err;
    }

    const char* path = filename ? filename : LOG_FILE;

    int count = 0;
    // Read all lines from the log file
    char** lines = read_all_lines(path, &count);
    
    if (!lines) {
        system->logs = NULL;
        system->num_logs = 0;
        // Logs are optional essentially, or empty file means no logs. 
        // Returning success as absence of logs might not be a critical failure for system start.
        ERROR success = {DEFAULT_SUCCESS, "Success (No logs loaded)"};
        return success;
    }

    // Allocate memory for the log array
    system->logs = malloc(sizeof(Log) * count);
    if (!system->logs) {
        free_lines(lines, count);
        ERROR err = {DEFAULT_ERROR, ERR_MSG_MALLOC_LOGS};
        return err;
    }

    int i = 0;
    for (int j = 0; j < count; j++) {
        char* line = lines[j];
        if (!line) continue;

        // Parse line: id ; username ; timestamp ; action
        // Example: 1 ; admin ; 2023... ; LOGIN
        
        char* token = strtok(line, ";");
        if (token) {
            
            unsigned int id = (unsigned int)atoi(token); 
            if (id <= 0) {
                continue;
            }
            
            // Check for duplicate Log ID
            int log_duplicate = 0;
            for(int k=0; k<i; k++){
                if(system->logs[k].identifier == id){
                    log_duplicate = 1;
                    break;
                }
            }
            if(log_duplicate){
                continue;
            }

            // Parse Username
            token = strtok(NULL, ";");
            if (token) {
                char* username = strdup(token);
                if(username) trim(username);

                // Parse Timestamp
                token = strtok(NULL, ";");
                if (token) {
                    char* timestamp = strdup(token);
                    if(timestamp) trim(timestamp);

                    // Parse Action
                    token = strtok(NULL, "\n");
                    if (token) {
                        char* action = strdup(token);
                        if(action) trim(action);

                        // Store parsed data into log structure
                        system->logs[i].identifier = id;
                        system->logs[i].username = username;
                        system->logs[i].timestamp = timestamp;
                        system->logs[i].action = action;
                        i++;
                    } else {
                        free(timestamp);
                        free(username);
                    }
                } else {
                    free(username);
                }
            }
        }
    }

    system->num_logs = i;
    free_lines(lines, count);
    ERROR success = {DEFAULT_SUCCESS, OK_MSG};
    return success;
}
