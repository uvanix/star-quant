package com.starquant.admin.web;

import com.starquant.core.R;
import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ProductClass;
import com.starquant.core.model.form.OptionType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@Tag(name = "字典管理")
@Slf4j
@CrossOrigin
@RequestMapping("/api/dict")
@RestController
@RequiredArgsConstructor
public class DictController {

    @Operation(summary = "网关")
    @GetMapping("/gatewayChannel")
    public R<List<OptionType>> gatewayList(boolean market) {
        List<OptionType> list = new ArrayList<>();
        for (GatewayChannel value : GatewayChannel.values()) {
            if (market && value.market) {
                list.add(new OptionType(value.name(), value.label, null));
            } else {
                list.add(new OptionType(value.name(), value.label, null));
            }
        }
        return R.of(list);
    }

    @Operation(summary = "交易所")
    @GetMapping("/exchange")
    public R<List<OptionType>> exchangeList() {
        List<OptionType> list = new ArrayList<>();
        for (Exchange value : Exchange.values()) {
            list.add(new OptionType(value.name(), value.label, null));
        }
        return R.of(list);
    }

    @Operation(summary = "产品类型")
    @GetMapping("/productClass")
    public R<List<OptionType>> productClassList() {
        List<OptionType> list = new ArrayList<>();
        for (ProductClass value : ProductClass.values()) {
            list.add(new OptionType(value.name(), value.label, null));
        }
        return R.of(list);
    }
}
