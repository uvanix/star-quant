package com.starquant.admin.repository.entity;

import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.GatewayUsage;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@Entity
@Table(name = "gateway", indexes = {
    @Index(name = "idx_name", columnList = "name")
})
public class GatewayEntity extends BaseEntity {

    @Id
    private String name;

    private String desc;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private GatewayChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 6)
    private GatewayUsage usage;

    private boolean autoConnect;

    private String marketGatewayId;

    private String subscribedContracts;

    private String settings;
}
