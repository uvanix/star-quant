package com.starquant.core.contract;

import com.starquant.core.IContract;
import com.starquant.core.constant.ContractType;
import com.starquant.core.model.Contract;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
public class SecondaryContract implements CompositeContract {

    private final List<IContract> memberContracts = new ArrayList<>();
    private final Contract contract;

    public SecondaryContract(Contract contract) {
        this.contract = buildContract(ContractType.SECONDARY, contract, true);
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
        SecondaryContract other = (SecondaryContract) obj;
        return Objects.equals(unifiedSymbol(), other.unifiedSymbol());
    }
}
