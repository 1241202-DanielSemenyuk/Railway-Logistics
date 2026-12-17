#include "../../commons.h"
#include "light_to_str.h"

char* light_to_str(const LightSignal ls){

    switch(ls){
        case LIGHT_RED:
            return RED;
        case LIGHT_YELLOW:
            return YELLOW;
        case LIGHT_GREEN:
            return GREEN;
        case LIGHT_RED_BLINKING:
            return RED_BLINK;
        default:
            return NULL;
    }
}