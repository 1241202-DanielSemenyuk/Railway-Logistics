.section    .text
                .global     median
# int median(int* vec, int length, int* me)
median:
    blez    a1,         fail                # if (length <= 0) return 0

    # Prologue
    addi    sp,         sp,             -16 # allocate 16 bytes on stack
    sw      ra,         12(sp)              # save ra
    sw      s0,         8(sp)               # save s0
    sw      s1,         4(sp)               # save s1
    sw      s2,         0(sp)               # save s2

    mv      s0,         a0                  # s0 = vec
    mv      s1,         a1                  # s1 = length
    mv      s2,         a2                  # s2 = me ptr

    li      a2,         1                   # order = 1 because median is always calculated with ascending order
    jal     sort_array                      # call sort_array

    beqz    a0,         fail_restore        # if (sort_array == 0) -> fail_restore

    mv      t0,         s1                  # t0 = length
    andi    t1,         t0,             1   # t1 = length % 2
    beqz    t1,         even_array          # if even -> go to even_array

odd_array:
    srai    t2,         t0,             1   # t2 = length / 2
    slli    t2,         t2,             2   # t2 = t2 * 4 (int = 4 bytes)
    add     t3,         s0,             t2  # t3 = &vec[length / 2]
    lw      t4,         0(t3)               # t4 = vec[length / 2]
    sw      t4,         0(s2)               # *me = value
    li      a0,         1                   # return 1
    j       end

even_array:
    srai    t2,         t0,             1   # t2 = mid = length / 2
    addi    t3,         t2,             -1  # t3 = mid - 1

    slli    t2,         t2,             2   # t2 = mid * 4
    slli    t3,         t3,             2   # t3 = (mid - 1) * 4

    add     t4,         s0,             t2  # t4 = &vec[mid]
    add     t5,         s0,             t3  # t5 = &vec[mid - 1]
    lw      t6,         0(t4)               # t6 = vec[mid]
    lw      t0,         0(t5)               # t0 = vec[mid - 1]
    add     t6,         t6,             t0  # sum = vec[mid] + vec[mid - 1]
    srai    t6,         t6,             1   # divide by 2
    sw      t6,         0(s2)               # *me = median
    li      a0,         1                   # return 1
    j       end

fail_restore:
    # Epilogue in case sort_array returns 0
    lw      ra,         12(sp)              # restore ra
    lw      s0,         8(sp)               # restore s0
    lw      s1,         4(sp)               # restore s1
    lw      s2,         0(sp)               # restore s2
    addi    sp,         sp,             16  # deallocate stack
    li      a0,         0                   # return 0
    ret

fail:
    li      a0,         0                   # return 0
    ret

end:
    # Epilogue: restore registers and deallocate stack
    lw      ra,         12(sp)              # restore ra
    lw      s0,         8(sp)               # restore s0
    lw      s1,         4(sp)               # restore s1
    lw      s2,         0(sp)               # restore s2
    addi    sp,         sp,             16  # deallocate stack
    ret
    