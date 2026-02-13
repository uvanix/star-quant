package com.starquant.gateway.binance;

import com.starquant.core.gateway.GatewaySettings;
import com.starquant.core.model.form.FormParameter;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
@NoArgsConstructor
public class BinanceGatewaySettings extends FormParameter implements GatewaySettings {

    private String apiKey;                 // API Key
    private String secretKey;              // Secret Key
    private boolean real;                  // 是否实盘
    private boolean isolated = false;      // 是否逐仓模式
    private String isolatedSymbol;         // 逐仓杠杆交易对
    private int maxLeverage = 5;           // 最大杠杆倍数
    private int timeout = 15000;
}
