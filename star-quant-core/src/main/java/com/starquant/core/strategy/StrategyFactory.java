package com.starquant.core.strategy;

import com.starquant.core.IStrategy;
import com.starquant.core.TickAware;
import com.starquant.core.model.Tick;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StrategyFactory implements TickAware {

    private final Map<String, IStrategy> strategyMap = new HashMap<>();

    public void add(IStrategy strategy) {
        strategyMap.put(strategy.name(), strategy);
    }

    public void remove(String name) {
        strategyMap.remove(name);
    }

    public IStrategy get(String name) {
        return strategyMap.get(name);
    }

    public List<IStrategy> all() {
        return strategyMap.values().stream().toList();
    }

    @Override
    public void onTick(Tick tick) {
        strategyMap.values().parallelStream().forEach(p -> p.onTick(tick));
    }
}
