package com.starquant.core.trade;

import lombok.experimental.UtilityClass;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@UtilityClass
public class TradeManager {

    private final Map<String, TradeAccount> accountMap = new ConcurrentHashMap<>();

    public void add(TradeAccount account) {
        accountMap.put(account.accountId(), account);
    }

    public void remove(String accountId) {
        accountMap.remove(accountId);
    }

    public TradeAccount get(String accountId) {
        return Optional.ofNullable(accountMap.get(accountId))
            .orElseThrow(() -> new NoSuchElementException("账户不存在: " + accountId));
    }

    public Stream<TradeAccount> list() {
        return accountMap.values().stream();
    }
}
