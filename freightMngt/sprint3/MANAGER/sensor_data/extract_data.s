.section .text
.global extract_data
extract_data:
    li t0, 0                    # i = 0
    li t1, 0                    # found = 0

search_token_loop:
    lbu t2, 0(a0)               # char atual de str
    beqz t2, token_not_found    # se não encontrar salta para token_not_found

    mv t3, a1                   # ponteiro token
    mv t4, a0                   # ponteiro str atual

compare_chars:
    lbu t5, 0(t3)               # token[k]
    beqz t5, check_delimiter    #  fim do token? verificar
    lbu t6, 0(t4)               # str[i+k]
    bne t5, t6, next_sensor       # se missmatch salta para next_sensor
    addi t3, t3, 1
    addi t4, t4, 1
    j compare_chars

check_delimiter:
    lbu t6, 0(t4)
    li t5, '&'
    beq t6, t5, token_found     # se for '&', correct key
    #se não for vai para next_sensor

next_sensor:
    # avançar até proximo '#'
    lbu t2, 0(a0)
    beqz t2, token_not_found
    li t5, '#'
    beq t2, t5, found_hash
    addi a0, a0, 1
    j next_sensor

found_hash:
    addi a0, a0, 1
    j search_token_loop

token_found:
    li t1, 1

find_unit:
    lbu t2, 0(a0)
    beqz t2, token_not_found
    li t5, 38                   # '&'
    bne t2, t5, skip_check
    lbu t6, 1(a0)
    li t5, 'u'
    beq t6, t5, unit_found

skip_check:
    addi a0, a0, 1
    j find_unit

unit_found:
    addi a0, a0, 6
    mv t4, a2

copy_unit:
    lbu t2, 0(a0)
    beqz t2, token_not_found
    li t5, 38                   # '&'
    beq t2, t5, end_unit
    sb t2, 0(t4)
    addi t4, t4, 1
    addi a0, a0, 1
    j copy_unit

end_unit:
    sb zero, 0(t4)          # termina a string

find_value:
    lbu t2, 0(a0)
    beqz t2, token_not_found
    li t5, 'v'
    bne t2, t5, skip_value
    lbu t6, 1(a0)
    li t5, 'a'
    beq t6, t5, value_found

skip_value:
    addi a0, a0, 1
    j find_value

value_found:
    addi a0, a0, 6              # saltar "value:"
    li t5, 0                    # num = 0

convert_digits:
    lbu t2, 0(a0)
    li t4, '0'
    blt t2, t4, end_digits
    li t4, '9'
    bgt t2, t4, end_digits
    addi t2, t2, -48            # subtrair '0'
    li t6, 10
    mul t5, t5, t6
    add t5, t5, t2
    addi a0, a0, 1
    j convert_digits

end_digits:
    sw t5, 0(a3)                # guardar
    li a0, 1
    ret

token_not_found:
    sb zero, 0(a2)              # unit = ""
    sw zero, 0(a3)              # value = 0
    li a0, 0
    ret

