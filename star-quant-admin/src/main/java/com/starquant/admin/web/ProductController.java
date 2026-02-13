package com.starquant.admin.web;

import com.starquant.admin.service.ProductService;
import com.starquant.admin.service.dto.ContractQueryParams;
import com.starquant.admin.service.dto.ProductQueryParams;
import com.starquant.admin.service.dto.RPage;
import com.starquant.core.R;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Product;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

@Tag(name = "产品管理")
@Slf4j
@CrossOrigin
@RequestMapping("/api/product")
@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "产品列表")
    @GetMapping
    public R<RPage<Product>> list(ProductQueryParams params) {
        return R.of(productService.list(params));
    }

    @Operation(summary = "保存产品")
    @PostMapping
    public R<Boolean> save(@RequestBody Product product) {
        Assert.notNull(product, "产品对象不能为空");
        return R.of(productService.save(product));
    }

    @Operation(summary = "合约列表")
    @GetMapping("/contracts")
    public R<RPage<Contract>> contracts(ContractQueryParams params) {
        Assert.notNull(params, "请求参数为空");
        return R.of(productService.contracts(params));
    }

    @Operation(summary = "合约信息")
    @GetMapping("/contract")
    public R<Contract> contract(GatewayChannel channel, String symbol) {
        Assert.notNull(channel, "网关渠道为空");
        Assert.notNull(symbol, "合约代码为空");
        return R.of(productService.contract(channel, symbol));
    }
}
