#include <stdio.h>
#include <unistd.h>

int main(void) {
    printf("ANDROIDARR_ELF_PROBE_OK\\n");
    printf("pid=%d\\n", (int)getpid());
    fflush(stdout);
    return 23;
}
