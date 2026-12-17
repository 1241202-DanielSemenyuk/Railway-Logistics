.section .data
.equ PASSWORD_OFFSET, 4
.equ KEY_OFFSET, 8

.section .text
.global check_password

# check_password(char* password, User* user)
# a0: password
# a1: user structure pointer

check_password:
    addi sp, sp, -32
    sw ra, 28(sp)
    sw s0, 24(sp)
    sw s1, 20(sp)
    sw s2, 16(sp)
    sw s3, 12(sp)
    sw s4, 8(sp)

    # check if password or user is null
    beqz a0, return_fail_early
    beqz a1, return_fail_early

    mv s0, a0                         # s0 = input password
    lw s1, PASSWORD_OFFSET(a1)        # s1 = user password
    lbu s2, KEY_OFFSET(a1)            # s2 = user key (unsigned)


    # allocate output buffer (strlen(password) + 1)
    call strlen
    addi a0, a0, 1                    # +1 for null terminator
    call malloc
    beqz a0, return_fail_early        # malloc failed
    mv s3, a0                         # s3 = encrypted password buffer (BASE POINTER)

    # encrypt_data(password, key, out)
    mv a0, s0                         # input password
    mv a1, s2                         # encryption key
    mv a2, s3                         # output buffer

    call encrypt_data
    beqz a0, return_fail_with_free    # encryption failed

    # compare encrypted input with stored password
    mv t2, s3                         # Use t2 to traverse encrypted buffer (keep s3 as base)
    
compare_passwords:
    lb t0, 0(s1)                      # load byte from correct password
    lb t1, 0(t2)                      # load byte from encrypted input

    beq t0, zero, check_end           # end of correct password?
    beq t1, zero, return_fail_with_free # encrypted password ended too soon
    bne t0, t1, return_fail_with_free   # bytes differ -> fail

    addi s1, s1, 1                    # next byte (correct password)
    addi t2, t2, 1                    # next byte (encrypted input)
    j compare_passwords

check_end:
    beq t1, zero, return_success      # both strings ended -> success
    j return_fail_with_free           # encrypted password longer -> fail

return_success:
    li s4, 1                          # Save success result
    j do_free

return_fail_with_free:
    li s4, 0                          # Save fail result
    j do_free

do_free:
    mv a0, s3                         # Prepare argument for free
    call free
    mv a0, s4                         # Restore return value
    j cleanup

return_fail_early:
    li a0, 0
    j cleanup_early

cleanup:
    lw s4, 8(sp)
    lw s3, 12(sp)
    lw s2, 16(sp)
    lw s1, 20(sp)
    lw s0, 24(sp)
    lw ra, 28(sp)
    addi sp, sp, 32
    ret

cleanup_early:
    lw s4, 8(sp)
    lw s3, 12(sp)
    lw s2, 16(sp)
    lw s1, 20(sp)
    lw s0, 24(sp)
    lw ra, 28(sp)
    addi sp, sp, 32
    ret
