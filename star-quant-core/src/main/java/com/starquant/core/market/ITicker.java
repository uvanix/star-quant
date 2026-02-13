package com.starquant.core.market;

import com.starquant.core.model.Contract;
import com.starquant.core.model.Tick;

import java.util.List;

public interface ITicker {

    Contract contract();

    List<Contract> memberContracts();

    void update(Tick tick);
}
