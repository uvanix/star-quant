package com.starquant.core.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RingArray<T> {

    private final int capacity;
    private final Object[] buffer;
    private int head = -1;   // 当前最新元素的位置（初始为-1表示空）
    private int size = 0;    // 当前元素数量

    public RingArray(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
        this.buffer = new Object[capacity];
    }

    public void clear() {
        head = -1;
        size = 0;
        Arrays.fill(buffer, null);
    }

    public boolean isFull() {
        return size == capacity;
    }

    /**
     * 添加元素
     *
     * @param element 要添加的元素
     */
    public void add(T element) {
        head = (head + 1) % capacity;
        buffer[head] = element;
        if (size < capacity) {
            size++;
        }
    }

    /**
     * 获取历史元素（0=最新，1=前一个...）
     *
     * @param history 历史偏移量（0 <= history < size）
     */
    @SuppressWarnings("unchecked")
    public T value(int history) {
        if (history < 0 || history >= size) {
            return null;
        }
        int pos = (head - history + capacity) % capacity;
        return (T) buffer[pos];
    }

    /**
     * 获取当前元素
     */
    public T value() {
        return value(0);
    }

    /**
     * 获取完整快照（按时间顺序：最旧元素在前）
     */
    @SuppressWarnings("unchecked")
    public List<T> snapshot() {
        List<T> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            // 从最旧元素开始：head - size + 1
            int pos = (head - size + 1 + i + 2 * capacity) % capacity;
            result.add((T) buffer[pos]);
        }
        return result;
    }
}
