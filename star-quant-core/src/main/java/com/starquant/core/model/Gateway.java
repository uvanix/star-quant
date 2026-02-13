package com.starquant.core.model;

import com.starquant.core.constant.ConnectionState;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.GatewayUsage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Schema(description = "网关信息")
@Accessors(chain = true)
@Data
public class Gateway {

    @Schema(description = "网关名称")
    private String name;

    @Schema(description = "网关描述")
    private String desc;

    @Schema(description = "网关类型")
    private GatewayChannel channel;

    @Schema(description = "网关用途")
    private GatewayUsage usage;

    @Schema(description = "自动连接")
    private boolean autoConnect;

    @Schema(description = "绑定的行情网关id")
    private String marketGatewayId;

    @Schema(description = "订阅的合约")
    private List<String> subscribedContracts;

    @Schema(description = "网关配置")
    private Object settings;

    @Schema(description = "网关状态")
    private ConnectionState state = ConnectionState.DISCONNECTED;
}
