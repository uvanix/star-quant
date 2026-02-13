package com.starquant.admin.web;

import com.starquant.admin.service.dto.RSet;
import com.starquant.core.R;
import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.ProductClass;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "数据管理")
@Slf4j
@CrossOrigin
@RequestMapping("/api/data")
@RestController
@RequiredArgsConstructor
public class DataController {

    @Operation(summary = "逐笔记录")
    @GetMapping("/trade/{exchange}/{productClass}/{symbol}")
    public R<RSet> trade(@PathVariable Exchange exchange,
                         @PathVariable ProductClass productClass,
                         @PathVariable String symbol,
                         @RequestParam LocalDate tradingDay,
                         @RequestParam(required = false, defaultValue = "0") long startTs,
                         @RequestParam(required = false, defaultValue = "0") long endTs) {
        return R.of(new RSet());
    }

    @Operation(summary = "tick行情")
    @GetMapping("/tick/{exchange}/{productClass}/{symbol}")
    public R<RSet> tick(@PathVariable Exchange exchange,
                        @PathVariable ProductClass productClass,
                        @PathVariable String symbol,
                        @RequestParam String startDay,
                        @RequestParam String endDay) {
        return R.of(new RSet());
    }

    @Operation(summary = "K线行情")
    @GetMapping("/kline/{exchange}/{productClass}/{symbol}")
    public R<RSet> kline(@PathVariable Exchange exchange,
                         @PathVariable ProductClass productClass,
                         @PathVariable String symbol,
                         @RequestParam String startDay,
                         @RequestParam String endDay,
                         @RequestParam String period) {
        return R.of(new RSet());
    }
}
