package com.starquant.admin.web;

import com.starquant.admin.service.TradeService;
import com.starquant.core.R;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.model.Bar;
import com.starquant.core.model.Order;
import com.starquant.core.model.Position;
import com.starquant.core.model.Trade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "手工交易")
@Slf4j
@CrossOrigin
@RequestMapping("/api/trade")
@RestController
@RequiredArgsConstructor
public class TradeController {

    private final TradeService tradeService;

    @Operation(summary = "K线")
    @GetMapping("kLine")
    public R<List<Bar>> kLine(String symbol, GatewayChannel gatewayChannel) {
        return R.of(tradeService.kLine(symbol, gatewayChannel));
    }

    @Operation(summary = "报单")
    @PostMapping("/submit")
    public R<Order> submit(@RequestBody Order order) {
        return R.of(tradeService.submit(order));
    }

    @Operation(summary = "撤单")
    @PostMapping("/cancel")
    public R<Order> cancel(@RequestBody Order order) {
        return R.of(tradeService.cancel(order));
    }

    @Operation(summary = "清仓")
    @PostMapping("/clear")
    public R<Void> clear(String gatewayId) {
        tradeService.clear(gatewayId);
        return R.empty();
    }

    @Operation(summary = "持仓")
    @GetMapping("positions")
    public R<List<Position>> positions(String gatewayId) {
        return R.of(tradeService.positions(gatewayId));
    }

    @Operation(summary = "订单")
    @GetMapping("orders")
    public R<List<Order>> orders(String gatewayId) {
        return R.of(tradeService.orders(gatewayId));
    }

    @Operation(summary = "成交")
    @GetMapping("trades")
    public R<List<Trade>> trades(String gatewayId) {
        return R.of(tradeService.trades(gatewayId));
    }
}
