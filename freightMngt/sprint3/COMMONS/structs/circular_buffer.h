#ifndef CIRCULAR_BUFFER_H
#define CIRCULAR_BUFFER_H

typedef struct CircularBuffer{
    int* buffer;
    int head;
    int tail;
    int length;
    int nelem;
}CircularBuffer;

#endif