package com.starquant.admin.service;

import com.starquant.admin.service.dto.ContractQueryParams;
import com.starquant.admin.service.dto.ProductQueryParams;
import com.starquant.admin.service.dto.RPage;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Product;

public interface ProductService {

    RPage<Product> list(ProductQueryParams params);

    boolean save(Product product);

    RPage<Contract> contracts(ContractQueryParams params);

    Contract contract(GatewayChannel channel, String symbol);
}
