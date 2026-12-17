#include "MANAGER/run_application.h"

int main(void) {
    ERROR err = run_application();
    if (err.error_code != DEFAULT_SUCCESS) {
        print_error(err);
        return 1;
    }
    return 0;
}