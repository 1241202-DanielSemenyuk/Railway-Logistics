.section .text
.global format_command
format_command:
    # a0 = op       (input string)
    # a1 = n        (número)
    # a2 = cmd      (output buffer)

format_command:
    # --- Prologue ---
    addi sp, sp, -16
    sw ra, 12(sp)
    sw s0, 8(sp)
    sw s1, 4(sp)

    mv s0, a0
    mv s1, a2

    # verificar string vazia
    lbu t0, 0(s0)
    beqz t0, error_handler

trim_start:
    li t1, ' '
    bne t0, t1, parse_first_char      
    addi s0, s0, 1                      # avança input
    lbu t0, 0(s0)
    bnez t0, trim_start
    j error_handler                     # caso: só tem espaços

parse_first_char:
    li t2, 'a'
    blt t0, t2, check_c1_valid          # já é maiscula ou símbolo
    li t2, 'z'
    bgt t0, t2, check_c1_valid
    addi t0, t0, -32                    # converter para uppercase

check_c1_valid:
    mv t3, t0
    li t1, 'G'
    beq t3, t1, parse_second_char
    li t1, 'R'
    beq t3, t1, parse_second_char
    li t1, 'Y'
    beq t3, t1, parse_second_char
    j error_handler                     # 1º char inválido


parse_second_char:
    addi s0, s0, 1                      
    lbu t0, 0(s0)
    beqz t0, error_handler              # caso acabar a string a meio

    li t2, 'a'
    blt t0, t2, check_c2_valid
    li t2, 'z'
    bgt t0, t2, check_c2_valid
    addi t0, t0, -32

check_c2_valid:
    mv t4, t0
    li t1, 'G'
    beq t3, t1, handle_g_cmd

    li t1, 'R'
    beq t3, t1, handle_r_cmd

    li t1, 'Y'
    beq t3, t1, handle_y_cmd

    j error_handler

handle_r_cmd:
    # R aceita E ou B
    li t1, 'E'
    beq t4, t1, valid_2char
    li t1, 'B'
    beq t4, t1, valid_2char
    j error_handler

handle_y_cmd:
    # Y aceita apenas E
    li t1, 'E'
    bne t4, t1, error_handler
    j valid_2char

handle_g_cmd:
    # G aceita E ou T
    li t1, 'E'
    beq t4, t1, valid_2char
    li t1, 'T'
    beq t4, t1, check_gth_3rd
    j error_handler

check_gth_3rd:
    # se chegamos até aqui, temos GT. verificar H.
    addi s0, s0, 1
    lbu t0, 0(s0)

    li t2, 'a'
    blt t0, t2, check_h 
    li t2, 'z'
    bgt t0, t2, check_h
    addi t0, t0, -32

check_h:
    li t1, 'H'
    bne t0, t1, error_handler

    # GTH válido. escrever.
    sb t3, 0(s1)
    sb t4, 1(s1)
    sb t0, 2(s1)
    addi s1, s1, 3              # avança output pointer
    j verify_end_gth

verify_end_gth: 
    addi s0, s0, 1
    lbu t0, 0(s0)

check_end_gth_loop:
    beqz t0, finish_gth_success 
    li t1, ' '
    bne t0, t1, error_handler   # Se não for espaço nem fim, é erro
    addi s0, s0, 1
    lbu t0, 0(s0)
    j check_end_gth_loop

finish_gth_success:
    sb zero, 0(s1)              # Coloca o \0 no final do buffer
    li a0, 1                    # Retorna 1 (sucesso)
    j exit_func

valid_2char:
    sb t3, 0(s1)
    sb t4, 1(s1)
    addi s1, s1, 2
    j verify_end_string

verify_end_string:
    addi s0, s0, 1
    lbu t0, 0(s0)

check_end:
    beqz t0, format_number
    li t1, ' '
    bne t0, t1, error_handler
    addi s0, s0, 1
    lbu t0, 0(s0)
    j check_end

format_number: 
    #validar limites
    bltz a1, error_handler
    li t1, 99
    bgt a1, t1, error_handler

    #escrever a ,
    li t0, ','
    sb t0, 0(s1)
    addi s1, s1, 1

    # conversão
    li t2, 10
    div t5, a1, t2
    rem t6, a1, t2

    addi t5, t5, '0'
    addi t6, t6, '0'

    sb t5, 0(s1)
    sb t6, 1(s1)
    sb zero, 2(s1)

    li a0, 1
    j exit_func

error_handler:
    # limpar buffer
    mv s1, a2                   # recuperar inicio do buffer
    sb zero, 0(s1)
    li a0, 0

exit_func:
    lw ra, 12(sp)
    lw s0, 8(sp)
    lw s1, 4(sp)
    addi sp, sp, 16
    ret
