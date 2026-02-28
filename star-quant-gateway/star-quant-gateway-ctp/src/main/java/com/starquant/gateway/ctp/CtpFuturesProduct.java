package com.starquant.gateway.ctp;

import com.starquant.core.constant.*;
import com.starquant.core.model.Product;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

import static com.starquant.core.constant.Exchange.*;
import static com.starquant.core.constant.TradeDuration.*;

@RequiredArgsConstructor
public enum CtpFuturesProduct {

    AP("苹果", CZCE, 1, 10, T0900_1500, T_NULL),
    CF("棉花", CZCE, 5, 5, T0900_1500, T2100_2300),
    CJ("红枣", CZCE, 5, 5, T0900_1500, T_NULL),
    CY("棉纱", CZCE, 5, 5, T0900_1500, T2100_2300),
    FG("玻璃", CZCE, 1, 20, T0900_1500, T2100_2300),
    JR("粳稻", CZCE, 1, 20, T0900_1500, T_NULL),
    LR("晚籼稻", CZCE, 1, 20, T0900_1500, T_NULL),
    MA("甲醇", CZCE, 1, 10, T0900_1500, T2100_2300),
    OI("菜籽油", CZCE, 1, 10, T0900_1500, T2100_2300),
    PF("短纤", CZCE, 2, 5, T0900_1500, T2100_2300),
    PK("花生", CZCE, 2, 5, T0900_1500, T_NULL),
    PL("丙烯", CZCE, 1, 20, T0900_1500, T_NULL),
    PM("普麦", CZCE, 1, 50, T0900_1500, T_NULL),
    PR("瓶片", CZCE, 2, 15, T0900_1500, T_NULL),
    PX("对二甲苯", CZCE, 2, 5, T0900_1500, T_NULL),
    RI("早籼稻", CZCE, 1, 20, T0900_1500, T_NULL),
    RM("菜籽粕", CZCE, 1, 10, T0900_1500, T2100_2300),
    RS("油菜籽", CZCE, 1, 10, T0900_1500, T_NULL),
    SA("纯碱", CZCE, 1, 20, T0900_1500, T2100_2300),
    SF("硅铁", CZCE, 2, 5, T0900_1500, T_NULL),
    SH("烧碱", CZCE, 1, 30, T0900_1500, T2100_2300),
    SM("锰硅", CZCE, 2, 5, T0900_1500, T_NULL),
    SR("白糖", CZCE, 1, 10, T0900_1500, T2100_2300),
    TA("精对苯二甲酸(PTA)", CZCE, 2, 5, T0900_1500, T2100_2300),
    UR("尿素", CZCE, 1, 20, T0900_1500, T_NULL),
    WH("强麦", CZCE, 1, 20, T0900_1500, T_NULL),
    ZC("动力煤", CZCE, 0.2, 100, T0900_1500, T2100_2300),


    a("黄大豆1号", DCE, 1, 10, T0900_1500, T2100_2300),
    b("黄大豆2号", DCE, 1, 10, T0900_1500, T2100_2300),
    bb("胶合板", DCE, 0.05, 500, T0900_1500, T_NULL),
    bz("纯苯", DCE, 1, 30, T0900_1500, T_NULL),
    c("玉米", DCE, 1, 10, T0900_1500, T2100_2300),
    cs("玉米淀粉", DCE, 1, 10, T0900_1500, T2100_2300),
    eb("苯乙烯", DCE, 1, 5, T0900_1500, T2100_2300),
    eg("乙二醇", DCE, 1, 10, T0900_1500, T2100_2300),
    fb("纤维板", DCE, 0.5, 10, T0900_1500, T_NULL),
    i("铁矿石", DCE, 0.5, 100, T0900_1500, T2100_2300),
    j("焦炭", DCE, 0.5, 100, T0900_1500, T2100_2300),
    jd("鸡蛋", DCE, 1, 10, T0900_1500, T_NULL),
    jm("焦煤", DCE, 0.5, 60, T0900_1500, T2100_2300),
    l("聚乙烯", DCE, 1, 5, T0900_1500, T2100_2300),
    lg("原木", DCE, 0.5, 90, T0900_1500, T_NULL),
    lh("生猪", DCE, 5, 16, T0900_1500, T_NULL),
    m("豆粕", DCE, 1, 10, T0900_1500, T2100_2300),
    p("棕榈油", DCE, 2, 10, T0900_1500, T2100_2300),
    pg("液化石油气", DCE, 1, 20, T0900_1500, T2100_2300),
    pp("聚丙烯", DCE, 1, 5, T0900_1500, T2100_2300),
    rr("粳米", DCE, 1, 10, T0900_1500, T2100_2300),
    v("聚氯乙烯", DCE, 1, 5, T0900_1500, T2100_2300),
    y("豆油", DCE, 2, 10, T0900_1500, T2100_2300),


    ad("铝合金", SHFE, 5, 10, T0900_1500, T2100_0100),
    ag("白银", SHFE, 1, 15, T0900_1500, T2100_0230),
    al("铝", SHFE, 5, 5, T0900_1500, T2100_0100),
    ao("氧化铝", SHFE, 1, 20, T0900_1500, T2100_0100),
    au("黄金", SHFE, 0.02, 1000, T0900_1500, T2100_0230),
    br("BR橡胶", SHFE, 5, 5, T0900_1500, T2100_2300),
    bu("石油沥青", SHFE, 1, 10, T0900_1500, T2100_2300),
    cu("铜", SHFE, 10, 5, T0900_1500, T2100_0100),
    fu("燃油", SHFE, 1, 10, T0900_1500, T2100_2300),
    hc("热卷", SHFE, 1, 10, T0900_1500, T2100_2300),
    ni("镍", SHFE, 10, 1, T0900_1500, T2100_0100),
    op("胶版印刷纸", SHFE, 2, 40, T0900_1500, T_NULL),
    pb("铅", SHFE, 5, 5, T0900_1500, T2100_0100),
    rb("螺纹钢", SHFE, 1, 10, T0900_1500, T2100_2300),
    ru("天然橡胶", SHFE, 5, 10, T0900_1500, T2100_2300),
    sn("锡", SHFE, 10, 1, T0900_1500, T2100_0100),
    sp("纸浆", SHFE, 2, 10, T0900_1500, T2100_2300),
    ss("不锈钢", SHFE, 5, 5, T0900_1500, T2100_0100),
    wr("线材", SHFE, 1, 10, T0900_1500, T_NULL),
    zn("沪锌", SHFE, 5, 5, T0900_1500, T2100_0100),


    bc("国际铜", INE, 10, 5, T0900_1500, T2100_0100),
    ec("集运欧线", INE, 0.1, 50, T0900_1500, T_NULL),
    lu("低硫油", INE, 1, 10, T0900_1500, T2100_2300),
    nr("20号胶", INE, 5, 10, T0900_1500, T2100_2300),
    sc("原油", INE, 0.1, 1000, T0900_1500, T2100_0230),


    lc("碳酸锂", GFEX, 20, 1, T0900_1500, T_NULL),
    pd("钯期货", GFEX, 0.05, 1000, T0900_1500, T_NULL),
    ps("多晶硅", GFEX, 5, 3, T0900_1500, T_NULL),
    pt("铂期货", GFEX, 0.05, 1000, T0900_1500, T_NULL),
    si("工业硅", GFEX, 5, 5, T0900_1500, T_NULL),


    IC("中证500股指期货", CFFEX, 0.2, 200, T0930_1500, T_NULL),
    IF("沪深300股指期货", CFFEX, 0.2, 300, T0930_1500, T_NULL),
    IH("上证50股指期货", CFFEX, 0.2, 200, T0930_1500, T_NULL),
    IM("中证1000股指期货", CFFEX, 0.2, 200, T0930_1500, T_NULL),
    T("十债", CFFEX, 0.005, 10000, T0930_1515, T_NULL),
    TF("五债", CFFEX, 0.005, 10000, T0930_1515, T_NULL),
    TL("三十债", CFFEX, 0.01, 10000, T0930_1515, T_NULL),
    TS("二债", CFFEX, 0.002, 10000, T0930_1515, T_NULL),
    ;

    public final String fullName;
    public final Exchange exchange;
    public final double priceTick;
    public final double volumeMultiple;
    public final TradeDuration dayTime;
    public final TradeDuration nightTime;

    public Product toProduct() {
        return Product.builder()
            .productId(name())
            .productName(fullName)
            .productClass(ProductClass.FUTURES)
            .exchange(exchange)
            .currency(Currency.CNY.name())
            .gatewayChannel(GatewayChannel.CTP)
            .priceTick(priceTick)
            .volumeMultiple(volumeMultiple)
            .dayTimeStart(dayTime.start)
            .dayTimeEnd(dayTime.end)
            .nightTimeStart(nightTime.start)
            .nightTimeEnd(nightTime.end)
            .build();
    }

    public static Optional<CtpFuturesProduct> of(String name) {
        for (CtpFuturesProduct value : values()) {
            if (value.name().equals(name)) {
                return Optional.of(value);
            }
        }
        return Optional.empty();
    }
}
