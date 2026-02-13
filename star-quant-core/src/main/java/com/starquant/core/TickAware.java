package com.starquant.core;

import com.starquant.core.model.Tick;

public interface TickAware {

    void onTick(Tick tick);
}
