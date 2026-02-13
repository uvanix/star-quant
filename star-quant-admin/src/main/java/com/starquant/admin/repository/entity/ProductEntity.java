package com.starquant.admin.repository.entity;

import com.starquant.core.constant.GatewayChannel;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@Entity
@Table(name = "product", indexes = {
    @Index(name = "idx_product_id", columnList = "product_id")
})
public class ProductEntity extends BaseEntity {

    @Id
    private String productId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private GatewayChannel gatewayChannel;

    @Lob
    private String dataStr;
}
