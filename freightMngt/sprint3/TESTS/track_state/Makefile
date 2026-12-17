CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g -I.. -I../../COMMONS
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

# CONFIGURAÇÃO:
SRCS := test_runner.c \
        ../unity.c \
        ../../COMMONS/types/TrackState/string_to_track_state.c \
        ../../COMMONS/types/TrackState/track_state_to_string.c \
        ../../COMMONS/types/TrackState/is_valid_track_state_string.c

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

debug: $(TARGET) .gdbinit
	qemu-riscv32 -L $(LIBRV32) -g 1234 $(TARGET) -S
