#include <stdio.h>
#include "draw_occupied_railtrack.h"

void draw_occupied_railtrack(void) {
    printf("\n");
    printf("        ⛔  RAIL TRACK OCCUPIED  ⛔\n");
    printf("\n");
    printf("             ___====____\n");
    printf("        ____|_[]_|_[]_|____\n");
    printf("       |  _     TRAIN     _ |\n");
    printf("=======|_|_|_____________|_|========\n");
    printf("        ||   ||   ||   ||\n");
    printf("========||===||===||===||========\n");
    printf("        ||   ||   ||   ||\n");
    printf("\n");
    printf("        Track occupied! Do NOT enter!\n");
    printf("\n");
}
