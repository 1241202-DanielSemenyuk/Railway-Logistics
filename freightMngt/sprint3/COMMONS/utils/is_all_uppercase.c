#include <ctype.h>

int is_all_uppercase(const char* str){
    
    while(*str){
        if(!isupper(*str)) return 0;
        str++;
    }

    return 1;
}