package com.starquant.core;

public interface Indicator extends BarAware {

    /**
     * 历史长度
     */
    int length();

    /**
     * 所有值
     */
    double[] values();

    /**
     * 平均值
     */
    double avg();

    /**
     * 最大值
     */
    double max();

    /**
     * 最小值
     */
    double min();

    /**
     * 获取历史值
     */
    double value(int history);

    /**
     * 获取历史默认值
     */
    default double value(int history, double defaultValue) {
        double value = value(history);
        return Double.isNaN(value) ? defaultValue : value;
    }

    /**
     * 获取当前值
     */
    default double value() {
        return value(0);
    }

    /**
     * 是否已经就绪
     */
    boolean isReady();

    /**
     * 计算指标
     */
    double calculate(double value);
}
