package com.starquant.admin.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starquant.admin.repository.ProductEntityRepository;
import com.starquant.admin.repository.entity.ProductEntity;
import com.starquant.admin.service.ProductService;
import com.starquant.admin.service.dto.ContractQueryParams;
import com.starquant.admin.service.dto.ProductQueryParams;
import com.starquant.admin.service.dto.RPage;
import com.starquant.core.IContract;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.contract.ContractManager;
import com.starquant.core.contract.ProductProvider;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Product;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ObjectMapper objectMapper;
    private final ProductEntityRepository repository;

    @SneakyThrows
    public ProductEntity convertTo(Product product) {
        return new ProductEntity()
            .setProductId(product.productId())
            .setGatewayChannel(product.gatewayChannel())
            .setDataStr(objectMapper.writeValueAsString(product));
    }

    @SneakyThrows
    public Product convertTo(ProductEntity gatewayEntity) {
        return objectMapper.readValue(gatewayEntity.getDataStr(), Product.class);
    }

    @Override
    public RPage<Product> list(ProductQueryParams params) {
        Predicate<Product> filter = product -> {
            boolean f = true;
            if (Objects.nonNull(params.gatewayChannel())) {
                f = product.gatewayChannel().equals(params.gatewayChannel());
            }
            if (f && Objects.nonNull(params.exchange())) {
                f = product.exchange().equals(params.exchange());
            }
            if (f && Objects.nonNull(params.productClass())) {
                f = product.productClass().equals(params.productClass());
            }
            if (f && Objects.nonNull(params.keyword())) {
                String key = params.keyword();
                f = product.productId().toLowerCase().contains(key)
                    || product.productName().toLowerCase().contains(key);
            }
            return f;
        };
        List<Product> list = ProductProvider.all().filter(filter).sorted().toList();
        return RPage.paginate(list, params.page(), params.pageSize());
    }

    @Override
    public boolean save(Product product) {
        if (StringUtils.hasText(product.productId())) {
            repository.save(convertTo(product));
            ProductProvider.save(product);
            return true;
        }
        return false;
    }

    @Override
    public RPage<Contract> contracts(ContractQueryParams params) {
        Predicate<IContract> filter = contract -> {
            boolean f = true;
            if (Objects.nonNull(params.gatewayChannel())) {
                f = contract.gatewayChannel().equals(params.gatewayChannel());
            }
            if (Objects.nonNull(params.exchange())) {
                f = contract.exchange().equals(params.exchange());
            }
            if (f && Objects.nonNull(params.productClass())) {
                f = contract.productClass().equals(params.productClass());
            }
            if (f && Objects.nonNull(params.productId())) {
                f = contract.underlyingSymbol().equalsIgnoreCase(params.productId());
            }
            if (f && Objects.nonNull(params.keyword())) {
                String key = params.keyword().toLowerCase();
                f = contract.symbol().toLowerCase().contains(key)
                    || contract.name().toLowerCase().contains(key)
                    || contract.contract().productName().contains(key);
            }
            return f;
        };
        List<Contract> list = ContractManager.all().filter(filter).map(IContract::contract).sorted().toList();
        return RPage.paginate(list, params.page(), params.pageSize());
    }

    @Override
    public Contract contract(GatewayChannel channel, String symbol) {
        return ContractManager.get(symbol, channel).map(IContract::contract).orElse(null);
    }

    @PostConstruct
    public void loadProduct() {
        List<ProductEntity> list = repository.findAll();
        for (ProductEntity product : list) {
            ProductProvider.save(convertTo(product));
        }
        log.info("加载自定义产品信息数量: {}", list.size());
    }
}
