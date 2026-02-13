package com.starquant.core.contract;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.starquant.core.constant.Direction;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.model.Product;
import lombok.experimental.UtilityClass;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Stream;

@UtilityClass
public class ProductProvider {

    private final Table<GatewayChannel, String, Product> productTable = HashBasedTable.create();

    public Stream<Product> all() {
        return productTable.values().stream();
    }

    public void build(Product product) {
        if (productTable.contains(product.gatewayChannel(), product.productId())) {
            return;
        }
        save(product);
    }

    public void save(Product product) {
        productTable.put(product.gatewayChannel(), product.productId(), product);
    }

    public Optional<Product> getOptional(GatewayChannel gatewayChannel, String productId) {
        return Optional.ofNullable(productTable.get(gatewayChannel, productId));
    }

    public Product get(GatewayChannel gatewayChannel, String productId) {
        return getOptional(gatewayChannel, productId).orElseThrow(() -> new NoSuchElementException("未找到产品信息"));
    }

    public double commission(GatewayChannel gatewayChannel, String productId, boolean closeToday,
                             int openVolume, double openPrice,
                             int closeVolume, double closePrice) {
        Product product = get(gatewayChannel, productId);
        return product.openCommission(openVolume, openPrice) + product.closeCommission(closeVolume, closePrice, closeToday);
    }

    public double profit(GatewayChannel gatewayChannel, String productId, boolean closeToday,
                         int openVolume, double openPrice,
                         int closeVolume, double closePrice,
                         Direction direction) {
        Product product = get(gatewayChannel, productId);
        return product.profit(openVolume, openPrice, closeVolume, closePrice, direction, closeToday);
    }
}
