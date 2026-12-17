CC = riscv32-linux-gcc
CFLAGS = -Wall -Wextra -fanalyzer -g -I.. -I../../MANAGER/init_system -I../../COMMONS
ARCHFLAGS = -march=rv32imd -mabi=ilp32d
LIBRV32 = ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot

SRCS := test_runner.c \
        ../unity.c \
        ../../MANAGER/init_system/load_trains.c \
        ../../MANAGER/init_system/load_tracks.c \
        ../../MANAGER/init_system/load_user.c \
        ../../MANAGER/init_system/load_sensors.c \
        ../../MANAGER/init_system/load_logs.c \
        ../../MANAGER/init_system/update_sensor_unit.c \
        ../../UI/Input/trim.c \
        ../../MANAGER/login_system/get_user_by_username.c \
        ../../MANAGER/railway_manager_system/get_train_by_id.c \
        ../../MANAGER/railway_manager_system/get_track_by_id.c \
        ../../COMMONS/utils/read_file.c \
        ../../COMMONS/utils/is_all_uppercase.c \
        ../../COMMONS/utils/error_handling.c \
        ../../COMMONS/utils/open_file.c \
        ../../COMMONS/types/TrackState/string_to_track_state.c \
        ../../COMMONS/types/TrackState/track_state_to_string.c \
        ../../COMMONS/types/TrackState/is_valid_track_state_string.c

ASMS := 

OBJS := $(SRCS:.c=.o) $(ASMS:.s=.o)

TARGET = test_runner.elf

all: $(TARGET)

$(TARGET): $(OBJS)
	$(CC) $(CFLAGS) $(ARCHFLAGS) -o $@ $^ -I$(LIBRV32)/usr/include -lm

%.o: %.c
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c $< -o $@ -I$(LIBRV32)/usr/include

%.o: %.s
	$(CC) $(CFLAGS) $(ARCHFLAGS) -c $< -o $@

clean:
	rm -f $(OBJS) $(TARGET)

run: $(TARGET)
	qemu-riscv32 -L $(LIBRV32) ./$(TARGET)
