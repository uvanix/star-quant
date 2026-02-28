package com.starquant.core.contract;

import com.starquant.core.IContract;
import com.starquant.core.constant.ContractType;
import com.starquant.core.model.Contract;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

@Slf4j
public class OptionChainContract implements CompositeContract {

    private final List<IContract> memberContracts;
    private final Contract contract;

    public OptionChainContract(List<IContract> memberContracts) {
        this.memberContracts = memberContracts;
        this.contract = buildContract(ContractType.OPTION_CHAIN, memberContracts.getFirst().contract(), false);
    }

    @Override
    public List<IContract> memberContracts() {
        return memberContracts;
    }

    @Override
    public Contract contract() {
        return contract;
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
}
