#include <syscall.h>
#include <stdlib.h>
#include <stdio.h>
#include <fcntl.h>
#include <unistd.h>

#define PIPE_FD 1

__attribute__((naked)) static long mysyscall1(unsigned long arg0, unsigned long nr) {
#if defined(__aarch64__)
    asm volatile("mov x8, x1\nsvc 0\nret\n":::"x8");
#else
    asm volatile("push {r7}\nmov r7, r1\nsvc 0\npop {r7}\nbx lr\n":::"memory");
#endif
}

__attribute__((naked)) static long mysyscall3(
    unsigned long a0, unsigned long a1, unsigned long a2, unsigned long nr) {
#if defined(__aarch64__)
    asm volatile("mov x8, x3\nsvc 0\nret\n":::"x8");
#else
    asm volatile("push {r7}\nmov r7, r3\nsvc 0\npop {r7}\nbx lr\n":::"memory");
#endif
}

__attribute__((naked)) static long mysyscall6(
    unsigned long a0, unsigned long a1, unsigned long a2,
    unsigned long a3, unsigned long a4, unsigned long a5, unsigned long nr) {
#if defined(__aarch64__)
    asm volatile("mov x8, x6\nsvc 0\nret\n":::"x8");
#else
    asm volatile("push {r4, r5, r7}\nldr r4, [sp, #12]\nldr r5, [sp, #16]\nldr r7, [sp, #20]\nsvc 0\npop {r4, r5, r7}\nbx lr\n":::"memory");
#endif
}

static unsigned long parse_int(char *s) {
    unsigned long val = 0;
    while (*s) { val = val * 10 + (unsigned long)(*s - '0'); s++; }
    return val;
}

void start_c(void *argblock) {
    int argc = (int)*(long *)argblock;
    char **argv = (char **)argblock + 1;

    if (argc < 3 || argc > 4)
        mysyscall1(1, __NR_exit_group);

    off64_t off = (off64_t)parse_int(argv[1]);
    char *target = argv[2];
    char *mode = (argc >= 4) ? argv[3] : (char *)0;

    int file_fd = (int)mysyscall3(
        (unsigned long)AT_FDCWD,
        (unsigned long)target,
        (unsigned long)O_RDONLY,
        __NR_openat);
    if (file_fd < 0)
        mysyscall1(1, __NR_exit_group);

    long ret = mysyscall6(
        (unsigned long)file_fd,
        (unsigned long)&off,
        PIPE_FD,
        (unsigned long)NULL,
        16,
        mode ? 0 : SPLICE_F_MOVE,
        __NR_splice);
    mysyscall1((unsigned long)(ret == 16 ? 0 : 1), __NR_exit_group);
}

__attribute__((naked)) void _start() {
#if defined(__aarch64__)
    asm(".extern start_c\nmov x0, sp\nb start_c\n");
#else
    asm(".extern start_c\nmov r0, sp\nb start_c\n");
#endif
}
