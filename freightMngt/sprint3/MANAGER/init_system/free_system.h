#ifndef FREE_SYSTEM_H
#define FREE_SYSTEM_H

#include "../../COMMONS/structs/system.h"

/**
 * @brief Frees all dynamically allocated memory within the System struct.
 * 
 * @param system Pointer to the System struct to be freed.
 */
void free_system(System* system);

#endif
