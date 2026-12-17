CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g -I.. -I../../MANAGER/login_system -I../../COMMONS
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

# CONFIGURAÇÃO:
SRCS := test_runner.c \
        ../unity.c \
        ../../MANAGER/login_system/get_user_by_username.c \
        ../../MANAGER/login_system/check_user.c

ASMS := ../../MANAGER/login_system/check_password.s ../../MANAGER/login_system/encrypt_data.s 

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
