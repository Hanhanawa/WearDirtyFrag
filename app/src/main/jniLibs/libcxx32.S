    .syntax unified
    .cpu cortex-a15
    .arm

    .data

    .include "include32.inc"

.equ SELINUX_CTX_LEN, 23

    .global libcxx_arm_start
    .global libcxx_arm_data
    .global libcxx_arm_len
    .global libcxx_arm_first_inst_copy

libcxx_arm_data:

.balign 4
arm_mutex_file:
    .asciz "/dev/df"
.balign 4
arm_dfm0_file:
    .asciz "/dev/dfm0"
.balign 4
arm_gate_file:
    .asciz "/dev/dfg0"
.balign 4
arm_selinux_ctx:
    .asciz "u:r:vendor_modprobe:s0"
arm_selinux_ctx_end:
.if (arm_selinux_ctx_end - arm_selinux_ctx) != SELINUX_CTX_LEN
.error "arm selinux ctx length drift"
.endif
.balign 4
arm_attr_exec:
    .asciz "/proc/self/attr/exec"
.balign 4
arm_exe_path:
    .asciz "/vendor/bin/insmod"
.balign 4
arm_ko_target:
    .ascii "/vendor/lib/libbinderdebug.so\0"
    .skip 32, 0
    .balign 4
    .global libcxx_arm_ko_target_off
libcxx_arm_ko_target_off:
    .int arm_ko_target - libcxx_arm_data

    .balign 4
libcxx_arm_start:
    push    {r0-r5, r7, lr}
    push    {r4-r7}

    mov     r7, #SYS_getuid
    svc     0
    cmp     r0, #0
    bne     arm_return

    movw32  r7, SYS_gettid
    svc     0
    cmp     r0, #1
    bne     arm_return

    movw32  r0, 0xFFFFFF9C
    adr     r1, arm_mutex_file
    movw32  r2, (O_CREAT|O_CLOEXEC)
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    cmp     r0, #0
    blt     arm_skipmark
    mov     r7, #SYS_close
    svc     0
arm_skipmark:

    movw32  r0, 0xFFFFFF9C
    adr     r1, arm_dfm0_file
    movw32  r2, O_RDONLY
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    cmp     r0, #0
    blt     arm_gate
    mov     r7, #SYS_close
    svc     0
    b       arm_return

arm_gate:
    movw32  r0, 0xFFFFFF9C
    adr     r1, arm_gate_file
    movw32  r2, (O_CREAT|O_EXCL|O_CLOEXEC)
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    cmp     r0, #0
    blt     arm_retry
    mov     r7, #SYS_close
    svc     0
    b       arm_go
arm_retry:
    movw32  r0, 0xFFFFFF9C
    adr     r1, arm_gate_file
    movw32  r7, SYS_unlink
    svc     0
arm_go:

    sub     sp, sp, #16

    movw32  r7, SYS_gettid
    svc     0
    str     r0, [sp, #8]

    mov     r0, #SIGCHLD
    mov     r1, #0
    mov     r2, #0
    mov     r3, #0
    mov     r4, #0
    mov     r7, #SYS_clone
    svc     0
    add     sp, sp, #16

    cmp     r0, #0
    bne     arm_return

    sub     sp, sp, #32

    mov     r0, #SIGCHLD
    mov     r1, #0
    mov     r2, #0
    mov     r3, #0
    mov     r4, #0
    mov     r7, #SYS_clone
    svc     0
    cmp     r0, #0
    bne     arm_myexit

    movw32  r0, 0xFFFFFF9C
    adr     r1, arm_attr_exec
    movw32  r2, (O_WRONLY|O_CLOEXEC)
    movw32  r7, SYS_openat
    svc     0
    adr     r1, arm_selinux_ctx
    mov     r2, #SELINUX_CTX_LEN
    mov     r7, #SYS_write
    svc     0

    adr     r1, arm_exe_path
    str     r1, [sp]
    adr     r1, arm_ko_target
    str     r1, [sp, #4]
    mov     r1, #0
    str     r1, [sp, #8]
    adr     r0, arm_exe_path
    mov     r1, sp
    mov     r2, #0
    mov     r7, #SYS_execve
    svc     0

arm_myexit:
    mov     r0, #1
    mov     r7, #SYS_exit
    svc     0

arm_return:
    pop     {r4-r7}
    pop     {r0-r5, r7, lr}
libcxx_arm_first_inst_copy:
    nop
    nop
    nop
    nop
arm_end:

libcxx_arm_end:
libcxx_arm_len:
    .int libcxx_arm_end - libcxx_arm_data

    .thumb
    .global libcxx_thumb_start
    .global libcxx_thumb_data
    .global libcxx_thumb_len
    .global libcxx_thumb_first_inst_copy

libcxx_thumb_data:

.balign 4
thumb_mutex_file:
    .asciz "/dev/df"
.balign 4
thumb_dfm0_file:
    .asciz "/dev/dfm0"
.balign 4
thumb_gate_file:
    .asciz "/dev/dfg0"
.balign 4
thumb_selinux_ctx:
    .asciz "u:r:vendor_modprobe:s0"
thumb_selinux_ctx_end:
.if (thumb_selinux_ctx_end - thumb_selinux_ctx) != SELINUX_CTX_LEN
.error "thumb selinux ctx length drift"
.endif
.balign 4
thumb_attr_exec:
    .asciz "/proc/self/attr/exec"
.balign 4
thumb_exe_path:
    .asciz "/vendor/bin/insmod"
.balign 4
thumb_ko_target:
    .ascii "/vendor/lib/libbinderdebug.so\0"
    .skip 32, 0
.balign 4
thumb_dfp0:
    .asciz "/dev/dfp0"
.balign 4
thumb_dfp1:
    .asciz "/dev/dfp1"
.balign 4
thumb_dfp2:
    .asciz "/dev/dfp2"
.balign 4
thumb_dfp3:
    .asciz "/dev/dfp3"
.balign 4
thumb_dfp4:
    .asciz "/dev/dfp4"
    .balign 4
    .global libcxx_thumb_ko_target_off
libcxx_thumb_ko_target_off:
    .int thumb_ko_target - libcxx_thumb_data

    .balign 4
    .thumb_func
libcxx_thumb_start:
    push    {r0-r5, r7, lr}
    push    {r4-r7}

    mov     r7, #SYS_getuid
    svc     0
    cmp     r0, #0
    bne     thumb_return

    movw32  r7, SYS_gettid
    svc     0
    cmp     r0, #1
    bne     thumb_return

    push    {r0-r3, r7}
    movw32  r0, 0xFFFFFF9C
    adr     r1, thumb_dfp0
    movw32  r2, (O_CREAT|O_EXCL|O_CLOEXEC)
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    mov     r7, #SYS_close
    svc     0
    pop     {r0-r3, r7}

    movw32  r0, 0xFFFFFF9C
    adr     r1, thumb_mutex_file
    movw32  r2, (O_CREAT|O_CLOEXEC)
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    cmp     r0, #0
    blt     thumb_skipmark
    mov     r7, #SYS_close
    svc     0
thumb_skipmark:

    movw32  r0, 0xFFFFFF9C
    adr     r1, thumb_dfm0_file
    movw32  r2, O_RDONLY
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    cmp     r0, #0
    blt     thumb_gate
    mov     r7, #SYS_close
    svc     0
    b       thumb_return

thumb_gate:
    movw32  r0, 0xFFFFFF9C
    adr     r1, thumb_gate_file
    movw32  r2, (O_CREAT|O_EXCL|O_CLOEXEC)
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    cmp     r0, #0
    blt     thumb_retry

    push    {r0-r3, r7}
    movw32  r0, 0xFFFFFF9C
    adr     r1, thumb_dfp1
    movw32  r2, (O_CREAT|O_EXCL|O_CLOEXEC)
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    mov     r7, #SYS_close
    svc     0
    pop     {r0-r3, r7}
    b       thumb_go

thumb_retry:
    movw32  r0, 0xFFFFFF9C
    adr     r1, thumb_gate_file
    movw32  r7, SYS_unlink
    svc     0
thumb_go:

    sub     sp, sp, #16

    movw32  r7, SYS_gettid
    svc     0
    str     r0, [sp, #8]

    mov     r0, #SIGCHLD
    mov     r1, #0
    mov     r2, #0
    mov     r3, #0
    mov     r4, #0
    mov     r7, #SYS_clone
    svc     0
    add     sp, sp, #16

    cmp     r0, #0
    beq     thumb_child

    push    {r0-r3, r7}
    movw32  r0, 0xFFFFFF9C
    adr     r1, thumb_dfp2
    movw32  r2, (O_CREAT|O_EXCL|O_CLOEXEC)
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    mov     r7, #SYS_close
    svc     0
    pop     {r0-r3, r7}
    b       thumb_eexist
thumb_child:
    sub     sp, sp, #32

    mov     r0, #SIGCHLD
    mov     r1, #0
    mov     r2, #0
    mov     r3, #0
    mov     r4, #0
    mov     r7, #SYS_clone
    svc     0
    cmp     r0, #0
    bne     thumb_myexit

    movw32  r0, 0xFFFFFF9C
    adr     r1, thumb_attr_exec
    movw32  r2, (O_WRONLY|O_CLOEXEC)
    movw32  r7, SYS_openat
    svc     0
    adr     r1, thumb_selinux_ctx
    mov     r2, #SELINUX_CTX_LEN
    mov     r7, #SYS_write
    svc     0

    push    {r0-r3, r7}
    movw32  r0, 0xFFFFFF9C
    adr     r1, thumb_dfp3
    movw32  r2, (O_CREAT|O_EXCL|O_CLOEXEC)
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    mov     r7, #SYS_close
    svc     0
    pop     {r0-r3, r7}

    adr     r1, thumb_exe_path
    str     r1, [sp]
    adr     r1, thumb_ko_target
    str     r1, [sp, #4]
    mov     r1, #0
    str     r1, [sp, #8]
    adr     r0, thumb_exe_path
    mov     r1, sp
    mov     r2, #0
    mov     r7, #SYS_execve
    svc     0

thumb_myexit:
    mov     r0, #1
    mov     r7, #SYS_exit
    svc     0

thumb_eexist:
    push    {r0-r3, r7}
    movw32  r0, 0xFFFFFF9C
    adr     r1, thumb_dfp4
    movw32  r2, (O_CREAT|O_EXCL|O_CLOEXEC)
    mov     r3, #0
    movw32  r7, SYS_openat
    svc     0
    mov     r7, #SYS_close
    svc     0
    pop     {r0-r3, r7}

thumb_return:
    pop     {r4-r7}
    pop     {r0-r5, r7, lr}
libcxx_thumb_first_inst_copy:
    nop
    nop
    nop
    nop
thumb_end:

libcxx_thumb_end:
libcxx_thumb_len:
    .int libcxx_thumb_end - libcxx_thumb_data

    .data
