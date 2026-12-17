CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g -I.. -I../../UI/Input -I../../COMMONS
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

SRCS := test_runner.c \
        ../unity.c \
        ../../UI/Input/trim.c

ASMS := 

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
	qemu-riscv32 -L $(LIBRV32) ./$(TARGET)
