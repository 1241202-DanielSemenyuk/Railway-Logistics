CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

SRCS := $(shell find . -path ./TESTS -prune -o -name '*.c' -print)
ASMS := $(shell find . -path ./TESTS -prune -o -name '*.s' -print)

OBJS := $(SRCS:.c=.o) $(ASMS:.s=.o)

TARGET = program.elf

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
	qemu-riscv32 -L $(LIBRV32) ./$(TARGET)
	make clean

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
