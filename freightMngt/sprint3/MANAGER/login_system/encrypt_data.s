    .section .text
    .globl encrypt_data
    .type encrypt_data, @function

encrypt_data:
    addi    sp, sp, -12          # Reserve stack
    sw      ra, 8(sp)
    sw      s0, 4(sp)
    sw      s1, 0(sp)

    mv      s0, a0               # s0 = in
    mv      s1, a2               # s1 = out

    # check null pointers
    beqz    s0, fail_clear

    # check key in range 1–26
    li      t0, 1
    blt     a1, t0, fail_clear
    li      t0, 26
    bgt     a1, t0, fail_clear

    li      t6, 26               # divisor for mod 26

loop_enc:
    lbu     t1, 0(s0)            # load next char
    beqz    t1, done_ok          # end of string?

    # check if between 'A' and 'Z'
    li      t2, 'A'
    blt     t1, t2, fail_clear
    li      t3, 'Z'
    bgt     t1, t3, fail_clear

    # t4 = (t1 - 'A' + key) % 26 + 'A'
    addi    t4, t1, -'A'
    add     t4, t4, a1
    rem     t4, t4, t6
    addi    t4, t4, 'A'

    sb      t4, 0(s1)            # store result
    addi    s0, s0, 1            # next input char
    addi    s1, s1, 1            # next output slot
    j       loop_enc

done_ok:
    sb      zero, 0(s1)          # null-terminate
    li      a0, 1                # return 1 (success)
    lw      ra, 8(sp)
    lw      s0, 4(sp)
    lw      s1, 0(sp)
    addi    sp, sp, 12
    ret

fail_clear:
    mv      t5, a2               # reset to start of output
    beqz    t5, fail_no_out      # if out == NULL, skip clearing
    sb      zero, 0(t5)          # out[0] = '\0'

fail_no_out:
    li      a0, 0                # return 0 (failure)
    lw      ra, 8(sp)
    lw      s0, 4(sp)
    lw      s1, 0(sp)
    addi    sp, sp, 12
    ret