package com.starquant.core.contract;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.starquant.core.constant.ContractType;
import com.starquant.core.constant.Direction;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ProductClass;
import com.starquant.core.model.Product;
import lombok.experimental.UtilityClass;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Stream;

@UtilityClass
public class ProductManager {

    private final Table<GatewayChannel, String, Product> productTable = HashBasedTable.create();

    public Stream<Product> all() {
        return productTable.values().stream();
    }

    public void add(Product product) {
        productTable.put(product.gatewayChannel(), product.productId(), product);
        if (GatewayChannel.CTP == product.gatewayChannel()) {
            if (ProductClass.FUTURES == product.productClass()) {
                ContractManager.add(product.toContract(ContractType.INDEX));
                ContractManager.add(product.toContract(ContractType.PRIMARY));
                ContractManager.add(product.toContract(ContractType.SECONDARY));
            } else if (ProductClass.OPTION == product.productClass()
                || ProductClass.SPOT_OPTION == product.productClass()) {
                ContractManager.add(product.toContract(ContractType.OPTION_CHAIN));
            }
        }
    }

    public Optional<Product> getOptional(GatewayChannel gatewayChannel, String productId) {
        return Optional.ofNullable(productTable.get(gatewayChannel, productId));
    }

    public Product get(GatewayChannel gatewayChannel, String productId) {
        return getOptional(gatewayChannel, productId)
            .orElseThrow(() -> new NoSuchElementException("未找到产品信息" + gatewayChannel + "-" + productId));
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
