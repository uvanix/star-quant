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

    private final Table<String, GatewayChannel, Product> productTable = HashBasedTable.create();

    public Stream<Product> all() {
        return productTable.values().stream();
    }

    public void add(Product product) {
        productTable.put(product.productId(), product.gatewayChannel(), product);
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

    public Optional<Product> getOptional(String productId, GatewayChannel gatewayChannel) {
        return Optional.ofNullable(productTable.get(productId, gatewayChannel));
    }

    public Product get(String productId, GatewayChannel gatewayChannel) {
        return getOptional(productId, gatewayChannel)
            .orElseThrow(() -> new NoSuchElementException("未找到产品 " + productId + "@" + gatewayChannel));
    }

    public double commission(String productId, GatewayChannel gatewayChannel,
                             int openVolume, double openPrice,
                             int closeVolume, double closePrice,
                             boolean closeToday) {
        Product product = get(productId, gatewayChannel);
        return product.openCommission(openVolume, openPrice) + product.closeCommission(closeVolume, closePrice, closeToday);
    }

    public double profit(String productId, GatewayChannel gatewayChannel,
                         int openVolume, double openPrice,
                         int closeVolume, double closePrice,
                         Direction direction, boolean closeToday) {
        Product product = get(productId, gatewayChannel);
        return product.profit(openVolume, openPrice, closeVolume, closePrice, direction, closeToday);
    }
}
