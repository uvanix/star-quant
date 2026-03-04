package com.starquant.core.contract;

import com.starquant.core.BarAware;
import com.starquant.core.IContract;
import com.starquant.core.TickAware;
import com.starquant.core.constant.ContractType;
import com.starquant.core.constant.PeriodUnit;
import com.starquant.core.market.KLine;
import com.starquant.core.model.Bar;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Tick;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
public class OptionChainContract implements IContract, TickAware, BarAware {

    private final Contract contract;
    private final KLine minuteKLine;

    private final List<IContract> members = new ArrayList<>();

    public OptionChainContract(Contract contract) {
        this.contract = buildContract(ContractType.OPTION_CHAIN, contract, false);
        this.minuteKLine = new KLine(1, PeriodUnit.MINUTE, 120, this::onBar);
    }

    @Override
    public int hashCode() {
        return Objects.hash(unifiedSymbol());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        OptionChainContract other = (OptionChainContract) obj;
        return Objects.equals(unifiedSymbol(), other.unifiedSymbol());
    }

    @Override
    public Contract contract() {
        return contract;
    }

    @Override
    public List<IContract> members() {
        return members;
    }

    @Override
    public KLine minuteKLine() {
        return minuteKLine;
    }

    @Override
    public void onTick(Tick tick) {
        // TODO 期权链合约合成Tick
    }

    @Override
    public void onBar(Bar bar) {
        log.info("Bar合成 {}", bar);
    }
}
