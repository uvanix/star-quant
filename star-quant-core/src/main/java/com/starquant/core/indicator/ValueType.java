package com.starquant.core.indicator;

import com.starquant.core.model.Bar;

public enum ValueType {

    /**
     * 开盘价
     */
    OPEN {
        @Override
        public double resolve(Bar bar) {
            return bar.openPrice();
        }
    },
    /**
     * 收盘价
     */
    CLOSE {
        @Override
        public double resolve(Bar bar) {
            return bar.closePrice();
        }
    },
    /**
     * 最高价
     */
    HIGH {
        @Override
        public double resolve(Bar bar) {
            return bar.highPrice();
        }
    },
    /**
     * 最低价
     */
    LOW {
        @Override
        public double resolve(Bar bar) {
            return bar.lowPrice();
        }
    },
    /**
     * 最高价、最低价的平均值
     */
    HL2 {
        @Override
        public double resolve(Bar bar) {
            return (bar.highPrice() + bar.lowPrice()) / 2;
        }
    },
    /**
     * 最高价、最低价和收盘价的平均值
     */
    HLC3 {
        @Override
        public double resolve(Bar bar) {
            return (bar.highPrice() + bar.lowPrice() + bar.closePrice()) / 3;
        }
    },
    /**
     * 重心价
     */
    HLCC4 {
        @Override
        public double resolve(Bar bar) {
            return (bar.highPrice() + bar.lowPrice() + bar.closePrice() * 2) / 4;
        }
    },
    /**
     * 开盘价、最高价、最低价和收盘价的平均值
     */
    OHLC4 {
        @Override
        public double resolve(Bar bar) {
            return (bar.openPrice() + bar.highPrice() + bar.lowPrice() + bar.closePrice()) / 4;
        }
    },
    /**
     * 当日累计成交量
     */
    VOL {
        @Override
        public double resolve(Bar bar) {
            return bar.volume();
        }
    },
    /**
     * K线成交量
     */
    VOL_DELTA {
        @Override
        public double resolve(Bar bar) {
            return bar.volumeDelta();
        }
    },
    /**
     * 实际持仓量
     */
    OI {
        @Override
        public double resolve(Bar bar) {
            return bar.openInterest();
        }
    },
    /**
     * 持仓量变化
     */
    OI_DELTA {
        @Override
        public double resolve(Bar bar) {
            return bar.openInterestDelta();
        }
    },
    ;

    public abstract double resolve(Bar bar);
}
