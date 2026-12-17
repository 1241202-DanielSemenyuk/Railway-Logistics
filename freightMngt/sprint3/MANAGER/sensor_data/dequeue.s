.section .text
.global dequeue_value

/* We recommend taking a look in the documentation to get a better understading
* of this queue implementation.
*/

dequeue_value:

    # a0 = buffer
    # a1 = length
    # a2 = &nelem
    # a3 = &tail
    # a4 = &head
    # a5 = &value

    lw t2, 0(a2)          # t2 = *nelem
    lw t3, 0(a3)          # t3 = *tail

    #Validations
    beqz t2, end_zero     # if *nelem == 0, then returns
    blez a1, end_zero     #if length is less than 0
    bltz t3, end_zero #if tail < 0



    slli t6, t3, 2        # offset = tail * 4
    add t6, a0, t6        # address = buffer + offset
    lw t5, 0(t6)          # t5 = buffer[tail]
    sw t5, 0(a5)          # *value = buffer[tail]

    addi t3, t3, 1
    rem t3, t3, a1        # tail = (tail + 1) % length
    sw t3, 0(a3)          

    addi t2, t2, -1
    sw t2, 0(a2)          # *nelem -= 1

    j end_one


end_one:
    li t6, 0x1
    mv a0, t6
    j end

end_zero:
    mv a0, x0
    j end

end:
    ret
