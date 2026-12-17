#ifndef CONSTANTS_H
#define CONSTANTS_H

#define DEFAULT_SUCCESS 1
#define DEFAULT_ERROR 0

#define OK_MSG "Success"

#define TTY "/dev/ttyACM0"
#define USER_FILE "FILES/user.txt"
#define TRACK_FILE "FILES/track.txt"
#define SENSOR_FILE "FILES/sensor.txt"
#define TRAIN_FILE "FILES/train.txt"
#define LOG_FILE "FILES/log.txt"

#define TEMPERATURE_KEYWORD "TEMP"
#define HUMIDITY_KEYWORD "HUM"

#define MAX_LINE_LENGTH 1024

// Error Messages
#define ERR_MSG_READ_LINES "Error reading lines from file."
#define ERR_MSG_MALLOC_TRAINS "Error: Memory allocation failed for Trains."
#define ERR_MSG_MALLOC_TRACKS "Error: Memory allocation failed for Tracks."
#define ERR_MSG_MALLOC_USERS "Error: Memory allocation failed for users array."
#define ERR_MSG_MALLOC_STRINGS "Error: Memory allocation failed for User strings."
#define ERR_MSG_MALLOC_LOGS "Error: Memory allocation failed for logs array."
#define ERR_MSG_SYSTEM_NULL "Error: System is NULL."

#define ERR_MSG_MALLOC_SENSOR "Error allocating memory for sensor buffer."
#define ERR_MSG_MISSING_SENSORS "Error: Missing required sensors (Temperature or Humidity)."
#define ERR_MSG_INVALID_CREDENTIALS "Invalid username or password."
#define ERR_MSG_INPUT_NULL "Error: Input is NULL."
#define ERR_MSG_MALLOC_TEMP_LIST "Error: Memory allocation failed for temporary log list."
#define ERR_MSG_INVALID_INPUT "Error: Invalid input."
#define ERR_MSG_NO_LOGS_FOUND "No logs found for user."
#define SUCCESS_MSG_LOGIN "Login Successful"

#define SUCCESS_MSG_EMPTY_BUFFER "Success (Empty)"
#define ERR_MSG_MALLOC_STRING "Error: Memory allocation failed for string."
#define ERR_MSG_READ_INPUT "Error reading input."
#define ERR_MSG_NULL_RESULT "Error: Result pointer is NULL."
#define ERR_MSG_MALLOC_ACTION "Error: Memory allocation failed for log action."

#define ERR_MSG_TRACK_NOT_FOUND "Error: Track does not exist."
#define ERR_MSG_TRAIN_NOT_FOUND "Error: Train does not exist."
#define ERR_MSG_TRAIN_ASSIGNED "Error: Train is already assigned to another Track."

#define ERR_MSG_MALLOC_MEDIAN "Error: Memory allocation failed for median calculation."
#define ERR_MSG_RESULT_NULL "Error: Result pointer is NULL."

#define ERR_MSG_GET_SENSORS "Error getting sensors data."
#define ERR_MSG_READ_USERNAME "Error reading username."
#define ERR_MSG_FILTER_LOGS "Error filtering logs."

#define ERR_MSG_READ_TRACK_ID "Error reading Track ID."
#define ERR_MSG_READ_TRAIN_ID "Error reading Train ID."
#define ERR_MSG_INVALID_OPTION "Invalid option. Cancelling operation."

#define ERR_MSG_NO_RESPONSE "Error: No response from sensor."
#define ERR_MSG_INVALID_COLOR "Error: Invalid light color."
#define ERR_MSG_MALLOC_CMD "Error: Memory allocation failed for command."
#define ERR_MSG_FORMAT_CMD "Error formatting command."
#define ERR_MSG_MALLOC_BUFFER "Error: Memory allocation failed for serial buffer."
#define ERR_MSG_READ_SERIAL "Error reading from serial port."
#define ERR_MSG_CREATE_LOG "Error creating log entry."
#define ERR_MSG_OPEN_LOG_FILE "Error opening log file."
#define ERR_MSG_WRITE_LOG "Error writing to log file."
#define ERR_MSG_MALLOC_LOG "Error: Memory allocation failed for Log."
#define ERR_MSG_INVALID_ARGS "Error: Invalid arguments."
#define ERR_MSG_LINE_NULL "Error: Line output pointer is NULL."
#define ERR_MSG_POINTER_NULL "Error: File or Log pointer is NULL."
#define ERR_MSG_RESULT_PTR_NULL "Error: Result pointer is NULL."

#define ERR_MSG_REQUEST_FAILED "Error: Failed to request sensor data."
#define ERR_MSG_WRITE_SERIAL "Error writing to serial port."
#define ERR_MSG_MALLOC_UNIT "Error: Memory allocation failed for sensor unit."
#define ERR_MSG_EXTRACT_DATA "Error extracting sensor data."
#define ERR_MSG_SENSOR_NULL "Sensor is NULL."
#define ERR_MSG_CONN_ARDUINO "Error connecting to Arduino."
#define ERR_MSG_TRAINS_NULL "Error: Trains pointer is NULL but count > 0."

#define ERR_MSG_MALLOC_PATH "Error: Memory allocation failed for output path."
#define ERR_MSG_OPEN_OUT_FILE "Error opening output file."
#define ERR_MSG_ERROR_WRITING_LOG "Error writing some logs."
#define SUCCESS_MSG_NO_LOGS "No logs to write."
#define ERR_MSG_FD_NULL "Error: FD pointer is NULL."

#define ERR_MSG_BUFFER_NULL "Error: Buffer is NULL."

#endif


