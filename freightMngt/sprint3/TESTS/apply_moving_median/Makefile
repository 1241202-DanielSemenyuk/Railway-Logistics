CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g -I.. -I../../MANAGER/sensor_data -I../../COMMONS
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

# CONFIGURAÇÃO ESPECÍFICA DESTE TESTE:
# Ajusta o caminho para encontrar o unity.c na raiz de TESTS (..)
SRCS := test_runner.c ../unity.c ../../MANAGER/sensor_data/apply_moving_median.c
# Ajusta o caminho para encontrar a implementação da função (ex: ../../asm/my_func.s)
ASMS := ../../COMMONS/utils/median.s ../../COMMONS/utils/sort_array.s

OBJS := $(SRCS:.c=.o) $(ASMS:.s=.o)

TARGET = test_runner.elf

all: $(TARGET)

$(TARGET): $(OBJS)
	$(CC) $(CFLAGS) $(ARCHFLAGS) -o $@ $^ -I$(LIBRV32)/usr/include

%.o: %.c
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c $< -o $@ -I$(LIBRV32)/usr/include

%.o: %.s
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c $< -o $@

clean:
	rm -f $(OBJS) $(TARGET)

run: $(TARGET)
	# Executa no QEMU e exibe o output do Unity
	qemu-riscv32 -L $(LIBRV32) ./$(TARGET)

debug: $(TARGET) .gdbinit
	@echo "Para depurar, abre outro terminal e executa:"
	@echo "  riscv32-linux-gdb --tui ./$(TARGET)"
	@echo
	@echo "Ou copia e cola este comando:"
	@echo -n "cd $(CURDIR) ; riscv32-linux-gdb --tui ./$(TARGET)" | xclip -selection clipboard
	qemu-riscv32 -L $(LIBRV32) -g 1234 $(TARGET) -S

define GDBINIT
target extended-remote localhost:1234
set sysroot ~/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot
break main
continue
endef

export GDBINIT

.gdbinit:
	@echo "$$GDBINIT" > .gdbinit
