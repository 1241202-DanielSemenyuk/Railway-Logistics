    .text                                         # C:9
    .globl decrypt_data                           # C:9
    .type decrypt_data, @function                 # C:9
decrypt_data:                                     # C:9
    addi    sp, sp, -16           # prologue      # C:9
    sw      ra, 12(sp)                             # C:9
    sw      s0, 8(sp)                              # C:9
    sw      s1, 4(sp)                              # C:9
    mv      s0, a2            # s0 = out         # C:6-7
    mv      s1, a0            # s1 = in          # C:6-7

    beq     a0, zero, .handle_nulls               # if (in == NULL)  # C:9-14 (input handling)
    beq     a2, zero, .handle_nulls               # if (out == NULL)

    # key check: if (key < 1 || key > 26) -> fail # C:16
    li      t0, 1
    blt     a1, t0, .key_fail                      # C:16
    li      t0, 26
    bgt     a1, t0, .key_fail                      # C:16

    li      t3, 26                                # divisor = 26    # C:16

.L_loop:                                         # C:18
    lbu     t1, 0(s1)         # c = in[i]        # C:18
    beq     t1, zero, .after_loop                 # if (c == '\0')  # C:18

    li      t4, 65                                # 'A' = 65        # C:19
    blt     t1, t4, .invalid_char                 # if (c < 'A')    # C:19
    li      t4, 90                                # 'Z' = 90        # C:19
    bgt     t1, t4, .invalid_char                 # if (c > 'Z')    # C:19

    # tmp = (c - 'A' - key + 26) % 26 + 'A'       # C:20
    addi    t2, t1, -65       # t2 = c - 'A'     # C:20
    sub     t2, t2, a1        # t2 -= key        # C:20
    add     t2, t2, t3        # t2 += 26         # C:20
    rem     t2, t2, t3        # t2 = t2 % 26     # C:20
    addi    t2, t2, 65        # t2 += 'A'        # C:20

    sb      t2, 0(s0)         # out[i] = result  # C:20
    addi    s1, s1, 1         # i++ (in ptr)     # C:18
    addi    s0, s0, 1         # out ptr++        # C:18
    j       .L_loop                                # C:18

.invalid_char:                                   # C:19
    mv		t5, a2			 # a2 = original out pointer
    sb		zero, 0(t5)		 # clear out[0]
    li      a0, 0            # return 0         # C:21
    lw      ra, 12(sp)                            # epilogue         # C:21
    lw      s0, 8(sp)                             # C:21
    lw      s1, 4(sp)                             # C:21
    addi    sp, sp, 16
    ret                                              # C:21

.key_fail:                                       # C:16
    mv		t5, a2
    sb 		zero, 0(t5)
    li      a0, 0            # return 0         # C:17
    lw      ra, 12(sp)                            # epilogue         # C:17
    lw      s0, 8(sp)                             # C:17
    lw      s1, 4(sp)                             # C:17
    addi    sp, sp, 16
    ret                                              # C:17

.handle_nulls:                                   # C:9-14
    beq     a2, zero, .return0_no_write           # if out == NULL   # C:11
    sb      zero, 0(a2)      # out[0] = '\0'     # C:11
.return0:                                        # C:11-12
    li      a0, 0            # return 0         # C:12
    lw      ra, 12(sp)                            # epilogue         # C:12
    lw      s0, 8(sp)                             # C:12
    lw      s1, 4(sp)                             # C:12
    addi    sp, sp, 16
    ret                                              # C:12

.return0_no_write:                                # C:12
    li      a0, 0            # return 0         # C:12
    lw      ra, 12(sp)                            # epilogue         # C:12
    lw      s0, 8(sp)                             # C:12
    lw      s1, 4(sp)                             # C:12
    addi    sp, sp, 16
    ret                                              # C:12

.after_loop:                                     # C:22
    sb      zero, 0(s0)       # out[strlen(in)] = '\0' # C:22
    li      a0, 1            # return 1         # C:22
    lw      ra, 12(sp)                            # epilogue         # C:22
    lw      s0, 8(sp)                             # C:22
    lw      s1, 4(sp)                             # C:22
    addi    sp, sp, 16
    ret                                              # C:22
