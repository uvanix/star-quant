package com.starquant.core;

import com.starquant.core.model.Bar;

public interface BarAware {

    void onBar(Bar bar);
}
