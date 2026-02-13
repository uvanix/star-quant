package com.starquant.gateway.ctp;

import com.starquant.core.gateway.GatewaySettings;
import com.starquant.core.model.form.FormParameter;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
@NoArgsConstructor
public class CtpGatewaySettings extends FormParameter implements GatewaySettings {

    private String userId;
    private String password;
    private String brokerName;
    private String brokerId;
    private List<String> hosts;
    private int mdPort;
    private int tdPort;
    private String appId;
    private String authCode;
    private int timeout = 15000;
}
