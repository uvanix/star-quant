package com.starquant.core.indicator;

import java.util.Arrays;

public class DoubleRingArray {

    private final int capacity;
    private final double[] buffer;
    private int head = -1;               // 当前最新元素的位置（初始为-1表示空）
    private int size = 0;                // 当前元素数量
    private double sum = 0.0;            // 当前所有元素的和

    public DoubleRingArray(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
        this.buffer = new double[capacity];
        this.clear();
    }

    public void clear() {
        head = -1;
        size = 0;
        sum = 0;
        Arrays.fill(buffer, Double.NaN);
    }

    public boolean isFull() {
        return size == capacity;
    }

    public void add(double value) {
        if (Double.isNaN(value)) {
            return;
        }
        if (size < capacity) {
            sum += value;
            size++;
        } else {
            sum += value - buffer[head];
        }
        head = (head + 1) % capacity;
        buffer[head] = value;
    }

    /**
     * 获取历史元素（0=最新，1=前一个...）
     *
     * @param history 历史偏移量（0 <= history < size）
     */
    public double value(int history) {
        if (history < 0 || history >= size) {
            return Double.NaN;
        }
        int pos = (head - history + capacity) % capacity;
        return buffer[pos];
    }

    public double value(int history, double defaultValue) {
        double value = value(history);
        return Double.isNaN(value) ? defaultValue : value;
    }

    public double value() {
        return value(0);
    }

    public double[] values() {
        return Arrays.copyOf(buffer, size);
    }

    public double avg() {
        if (isFull()) {
            return sum / size;
        }
        return Double.NaN;
    }

    public double max() {
        return Arrays.stream(buffer).max().orElse(Double.NaN);
    }

    public double min() {
        return Arrays.stream(buffer).min().orElse(Double.NaN);
    }
}
