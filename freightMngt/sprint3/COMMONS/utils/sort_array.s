    .section    .text
    .global     sort_array

    #int sort_array(int* vec,    int length,char order);
sort_array:
    blez    a1,         fail                        # if (length <= 0)

    li      t0,         0                           # int i = 0

outer_loop:
    add     t1,         zero,               a1      # t1 = array length

    addi    t1,         t1,                 -1      # t1 = length - i - 1
    sub     t1,         t1,                 t0      # t1 = length - i - 1

    blez    t1,         end                         # if (t1 <= 0) end outer loop and the program

    li      t2,         0                           # int j = 0

inner_loop:
    bge     t2,         t1,                 increment_outer_loop  # if (j >= length - i - 1) goes to next i

    slli    t3,         t2,                 2       # t3 = j * 4 (4 bytes = 1 int)
    add     t4,         a0,                 t3      # t4 = &vec[j]
    lw      t5,         0(t4)                       # t5 = vec[j]
    lw      t6,         4(t4)                       # t6 = vec[j+1]

    beqz    a2,         check_descending            # if (order == 0) descending else ascending

check_ascending:
    ble     t5,         t6,                 keep # if (vec[j] <= vec[j+1]) keep as it is 
    j       swap

check_descending:
    bge     t5,         t6,                 keep # if (vec[j] >= vec[j+1]) keep as it is

swap:
    sw      t6,         0(t4)
    sw      t5,         4(t4)

keep:
    addi    t2,         t2,                 1       #j++
    j       inner_loop

increment_outer_loop:
    addi    t0,         t0,                 1       #i++
    j       outer_loop

end:
    li      a0,         1                           #return 1 if it succeeds
    ret

fail:
    li      a0,         0                           #return 0 if it does not succeed
    ret
