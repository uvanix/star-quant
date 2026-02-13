package com.starquant.admin.web;

import com.starquant.admin.service.GatewayService;
import com.starquant.core.R;
import com.starquant.core.constant.GatewayUsage;
import com.starquant.core.model.Gateway;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "网关管理")
@Slf4j
@CrossOrigin
@RequestMapping("/api/gateway")
@RestController
@RequiredArgsConstructor
public class GatewayController {

    private final GatewayService gatewayService;

    @Operation(summary = "网关列表")
    @GetMapping
    public R<List<Gateway>> list(GatewayUsage usage) {
        return R.of(gatewayService.list(usage));
    }

    @Operation(summary = "创建网关")
    @PostMapping
    public R<Boolean> create(@RequestBody Gateway gateway) {
        Assert.notNull(gateway, "网关配置对象不能为空");
        return R.of(gatewayService.create(gateway));
    }

    @Operation(summary = "删除网关")
    @DeleteMapping
    public R<Boolean> delete(String gatewayId) {
        Assert.hasText(gatewayId, "网关ID不能为空");
        return R.of(gatewayService.delete(gatewayId));
    }

    @Operation(summary = "修改网关")
    @PutMapping
    public R<Boolean> update(@RequestBody Gateway gateway) {
        Assert.notNull(gateway, "网关配置对象不能为空");
        return R.of(gatewayService.update(gateway));
    }

    @Operation(summary = "网关连线")
    @GetMapping("/connection")
    public R<Boolean> connect(String gatewayId) {
        Assert.hasText(gatewayId, "网关ID不能为空");
        gatewayService.connect(gatewayId);
        return R.of(true);
    }

    @Operation(summary = "网关断开")
    @DeleteMapping("/connection")
    public R<Boolean> disconnect(String gatewayId) {
        Assert.hasText(gatewayId, "网关ID不能为空");
        gatewayService.disconnect(gatewayId);
        return R.of(true);
    }

    @Operation(summary = "合约订阅")
    @GetMapping("/subscribe")
    public R<Boolean> subscribe(String gatewayId, String symbol) {
        Assert.hasText(gatewayId, "网关ID不能为空");
        Assert.hasText(symbol, "合约代码不能为空");
        return R.of(gatewayService.subscribe(gatewayId, symbol));
    }

    @Operation(summary = "合约退订")
    @DeleteMapping("/unsubscribe")
    public R<Boolean> unsubscribe(String gatewayId, String symbol) {
        Assert.hasText(gatewayId, "网关ID不能为空");
        Assert.hasText(symbol, "合约代码不能为空");
        return R.of(gatewayService.unsubscribe(gatewayId, symbol));
    }
}
