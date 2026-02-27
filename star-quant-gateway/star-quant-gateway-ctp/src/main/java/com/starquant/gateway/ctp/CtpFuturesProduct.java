package com.starquant.gateway.ctp;

import com.starquant.core.constant.*;
import com.starquant.core.model.Product;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

import static com.starquant.core.constant.Exchange.*;
import static com.starquant.core.constant.TradeDuration.*;

@RequiredArgsConstructor
public enum CtpFuturesProduct {

    AP("苹果", CZCE, 1, 10, DAY_TIME_1, List.of()),
    CF("棉花", CZCE, 5, 5, DAY_TIME_1, NIGHT_TIME_1),
    CJ("红枣", CZCE, 5, 5, DAY_TIME_1, List.of()),
    CY("棉纱", CZCE, 5, 5, DAY_TIME_1, NIGHT_TIME_1),
    FG("玻璃", CZCE, 1, 20, DAY_TIME_1, NIGHT_TIME_1),
    JR("粳稻", CZCE, 1, 20, DAY_TIME_1, List.of()),
    LR("晚籼稻", CZCE, 1, 20, DAY_TIME_1, List.of()),
    MA("甲醇", CZCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    OI("菜籽油", CZCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    PF("短纤", CZCE, 2, 5, DAY_TIME_1, NIGHT_TIME_1),
    PK("花生", CZCE, 2, 5, DAY_TIME_1, List.of()),
    PL("丙烯", CZCE, 1, 20, DAY_TIME_1, List.of()),
    PM("普麦", CZCE, 1, 50, DAY_TIME_1, List.of()),
    PR("瓶片", CZCE, 2, 15, DAY_TIME_1, List.of()),
    PX("对二甲苯", CZCE, 2, 5, DAY_TIME_1, List.of()),
    RI("早籼稻", CZCE, 1, 20, DAY_TIME_1, List.of()),
    RM("菜籽粕", CZCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    RS("油菜籽", CZCE, 1, 10, DAY_TIME_1, List.of()),
    SA("纯碱", CZCE, 1, 20, DAY_TIME_1, NIGHT_TIME_1),
    SF("硅铁", CZCE, 2, 5, DAY_TIME_1, List.of()),
    SH("烧碱", CZCE, 1, 30, DAY_TIME_1, NIGHT_TIME_1),
    SM("锰硅", CZCE, 2, 5, DAY_TIME_1, List.of()),
    SR("白糖", CZCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    TA("精对苯二甲酸(PTA)", CZCE, 2, 5, DAY_TIME_1, NIGHT_TIME_1),
    UR("尿素", CZCE, 1, 20, DAY_TIME_1, List.of()),
    WH("强麦", CZCE, 1, 20, DAY_TIME_1, List.of()),
    ZC("动力煤", CZCE, 0.2, 100, DAY_TIME_1, NIGHT_TIME_1),


    a("黄大豆1号", DCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    b("黄大豆2号", DCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    bb("胶合板", DCE, 0.05, 500, DAY_TIME_1, List.of()),
    bz("纯苯", DCE, 1, 30, DAY_TIME_1, List.of()),
    c("玉米", DCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    cs("玉米淀粉", DCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    eb("苯乙烯", DCE, 1, 5, DAY_TIME_1, NIGHT_TIME_1),
    eg("乙二醇", DCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    fb("纤维板", DCE, 0.5, 10, DAY_TIME_1, List.of()),
    i("铁矿石", DCE, 0.5, 100, DAY_TIME_1, NIGHT_TIME_1),
    j("焦炭", DCE, 0.5, 100, DAY_TIME_1, NIGHT_TIME_1),
    jd("鸡蛋", DCE, 1, 10, DAY_TIME_1, List.of()),
    jm("焦煤", DCE, 0.5, 60, DAY_TIME_1, NIGHT_TIME_1),
    l("聚乙烯", DCE, 1, 5, DAY_TIME_1, NIGHT_TIME_1),
    lg("原木", DCE, 0.5, 90, DAY_TIME_1, List.of()),
    lh("生猪", DCE, 5, 16, DAY_TIME_1, List.of()),
    m("豆粕", DCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    p("棕榈油", DCE, 2, 10, DAY_TIME_1, NIGHT_TIME_1),
    pg("液化石油气", DCE, 1, 20, DAY_TIME_1, NIGHT_TIME_1),
    pp("聚丙烯", DCE, 1, 5, DAY_TIME_1, NIGHT_TIME_1),
    rr("粳米", DCE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    v("聚氯乙烯", DCE, 1, 5, DAY_TIME_1, NIGHT_TIME_1),
    y("豆油", DCE, 2, 10, DAY_TIME_1, NIGHT_TIME_1),


    ad("铝合金", SHFE, 5, 10, DAY_TIME_1, NIGHT_TIME_2),
    ag("白银", SHFE, 1, 15, DAY_TIME_1, NIGHT_TIME_3),
    al("铝", SHFE, 5, 5, DAY_TIME_1, NIGHT_TIME_2),
    ao("氧化铝", SHFE, 1, 20, DAY_TIME_1, NIGHT_TIME_2),
    au("黄金", SHFE, 0.02, 1000, DAY_TIME_1, NIGHT_TIME_3),
    br("BR橡胶", SHFE, 5, 5, DAY_TIME_1, NIGHT_TIME_1),
    bu("石油沥青", SHFE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    cu("铜", SHFE, 10, 5, DAY_TIME_1, NIGHT_TIME_2),
    fu("燃油", SHFE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    hc("热卷", SHFE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    ni("镍", SHFE, 10, 1, DAY_TIME_1, NIGHT_TIME_2),
    op("胶版印刷纸", SHFE, 2, 40, DAY_TIME_1, List.of()),
    pb("铅", SHFE, 5, 5, DAY_TIME_1, NIGHT_TIME_2),
    rb("螺纹钢", SHFE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    ru("天然橡胶", SHFE, 5, 10, DAY_TIME_1, NIGHT_TIME_1),
    sn("锡", SHFE, 10, 1, DAY_TIME_1, NIGHT_TIME_2),
    sp("纸浆", SHFE, 2, 10, DAY_TIME_1, NIGHT_TIME_1),
    ss("不锈钢", SHFE, 5, 5, DAY_TIME_1, NIGHT_TIME_2),
    wr("线材", SHFE, 1, 10, DAY_TIME_1, List.of()),
    zn("沪锌", SHFE, 5, 5, DAY_TIME_1, NIGHT_TIME_2),


    bc("国际铜", INE, 10, 5, DAY_TIME_1, NIGHT_TIME_2),
    ec("集运欧线", INE, 0.1, 50, DAY_TIME_1, List.of()),
    lu("低硫油", INE, 1, 10, DAY_TIME_1, NIGHT_TIME_1),
    nr("20号胶", INE, 5, 10, DAY_TIME_1, NIGHT_TIME_1),
    sc("原油", INE, 0.1, 1000, DAY_TIME_1, NIGHT_TIME_3),


    lc("碳酸锂", GFEX, 20, 1, DAY_TIME_4, List.of()),
    pd("钯期货", GFEX, 0.05, 1000, DAY_TIME_4, List.of()),
    ps("多晶硅", GFEX, 5, 3, DAY_TIME_4, List.of()),
    pt("铂期货", GFEX, 0.05, 1000, DAY_TIME_4, List.of()),
    si("工业硅", GFEX, 5, 5, DAY_TIME_4, List.of()),


    IC("中证500股指期货", CFFEX, 0.2, 200, DAY_TIME_2, List.of()),
    IF("沪深300股指期货", CFFEX, 0.2, 300, DAY_TIME_2, List.of()),
    IH("上证50股指期货", CFFEX, 0.2, 200, DAY_TIME_2, List.of()),
    IM("中证1000股指期货", CFFEX, 0.2, 200, DAY_TIME_2, List.of()),
    T("十债", CFFEX, 0.005, 10000, DAY_TIME_3, List.of()),
    TF("五债", CFFEX, 0.005, 10000, DAY_TIME_3, List.of()),
    TL("三十债", CFFEX, 0.01, 10000, DAY_TIME_3, List.of()),
    TS("二债", CFFEX, 0.002, 10000, DAY_TIME_3, List.of()),
    ;

    public final String fullName;
    public final Exchange exchange;
    public final double priceTick;
    public final double volumeMultiple;
    public final List<TradeDuration> dayTime;
    public final List<TradeDuration> nightTime;

    public Product toProduct() {
        return Product.builder()
            .productId(name())
            .productName(fullName)
            .exchange(exchange)
            .productClass(ProductClass.FUTURES)
            .gatewayChannel(GatewayChannel.CTP)
            .currency(Currency.CNY.name())
            .priceTick(priceTick)
            .volumeMultiple(volumeMultiple)
            .dayTime(dayTime)
            .nightTime(nightTime)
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
