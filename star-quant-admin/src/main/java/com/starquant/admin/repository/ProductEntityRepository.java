package com.starquant.admin.repository;

import com.starquant.admin.repository.entity.ProductEntity;
import org.springframework.data.repository.ListCrudRepository;

public interface ProductEntityRepository extends ListCrudRepository<ProductEntity, String> {

}
