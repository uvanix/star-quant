package com.starquant.core.trade;

import com.starquant.core.constant.Direction;
import com.starquant.core.model.Order;
import lombok.Builder;

import java.util.List;

@Builder(toBuilder = true)
public record OrderTrade(
    String id,
    String name,
    long systemTimestamp,
    long actionTimestamp,
    Direction direction,
    List<Order> openOrder,
    List<Order> closeOrder
) {
}
