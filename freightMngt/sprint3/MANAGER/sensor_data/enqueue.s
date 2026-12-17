#Implement the int enqueue value(int* buffer, int length, int
#*nelem, int* tail, int* head, int value) function that insert the value into
#buffer. However, if the buffer is full, the oldest element should be removed to insert
#the new one. It should return 1 if after insertion the buffer is full, 0 otherwise.

	.section .text
	.global enqueue_value
	.extern dequeue_value
	
# int enqueue_value(int* buffer, int length, int *nelem, int* tail, int* head, int value)

enqueue_value:

	#Arguments:
	# a0 = *buffer
	# a1 = length
	# a2 = *nelem
	# a3 = *tail
	# a4 = *head
	# a5 = value

	#Validations

    	blez a1, invalid_buffer   # if length <= 0, jump to return -1
    	beqz a0, invalid_buffer   # if buffer == NULL, jump to return -1
    	beqz a2, invalid_buffer   # if *nelem pointer is NULL, jump to return -1
    	beqz a3, invalid_buffer
    	beqz a4, invalid_buffer

	lw t4, 0(a2) 			#t4 = *nelem
	bne t4, a1, skip_dequeue 	#skips dequeue if *nelem == length


	addi sp, sp, -16		#reserve 16 bytes on stack
	sw ra, 12(sp)
	addi t0, sp, 8			#reserve 4 bytes for value to be used in dequeue
	sw a5, 4(sp)
	sw a0, 0(sp)

	mv a5, t0 			# moves &dummy to a5 to be passed as parameter

	call dequeue_value

	lw a5, 4(sp)
	lw a0, 0(sp)
    lw ra, 12(sp) 			# restores return address
	addi sp, sp, 16 		# restores stack

skip_dequeue:

	lw t0, 0(a4)
	slli t1, t0, 2
	add t2, a0, t1
	sw a5, 0(t2)			# stores the value into buffer[*head]

	addi t0, t0, 1
	rem t0, t0, a1
	sw t0, 0(a4)			# these 3 instructions update head value *head = (*head + 1) % length;

	lw t4, 0(a2)
	blt t4, a1, increment_nelem 	#checks if nelem is lower than length (in that case needs updating)
	j check_full

increment_nelem:

	addi t4, t4, 1
	sw t4, 0(a2)

check_full:

	lw t4, 0(a2)
	bne t4, a1, not_full
	li a0, 1
	j end

not_full:

	li a0, 0
	j end

invalid_buffer:

	li a0, -1
	j end

end:
	ret

