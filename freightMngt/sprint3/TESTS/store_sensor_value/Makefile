CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g -I.. -I../../MANAGER/sensor_data -I../../COMMONS
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

# CONFIGURAÇÃO:
SRCS := test_runner.c \
        ../unity.c \
        ../../MANAGER/sensor_data/store_value_in_sensor.c

# LINK TO ENQUEUE ASM
ASMS := ../../MANAGER/sensor_data/enqueue.s ../../MANAGER/sensor_data/dequeue.s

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

debug: $(TARGET) .gdbinit
	qemu-riscv32 -L $(LIBRV32) -g 1234 $(TARGET) -S
