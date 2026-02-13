package com.starquant.gateway.ctp;

import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.TradeDuration;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;

import static com.starquant.core.constant.Exchange.*;
import static com.starquant.core.constant.TradeDuration.*;

@RequiredArgsConstructor
public enum CtpFuturesProduct {

    TA("精对苯二甲酸", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    ZC("动力煤", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    RM("菜籽粕", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    OI("菜籽油", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    SR("白糖", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    MA("甲醇", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    CF("棉花", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    FG("玻璃", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    CY("棉纱", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    PF("短纤", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    SH("烧碱", CZCE, DAY_TIME_1, NIGHT_TIME_1),
    SA("纯碱", CZCE, DAY_TIME_1, NIGHT_TIME_1),

    PR("瓶片", CZCE, DAY_TIME_1, List.of()),
    PL("丙烯", CZCE, DAY_TIME_1, List.of()),
    BZ("纯苯", CZCE, DAY_TIME_1, List.of()),
    LR("晚稻", CZCE, DAY_TIME_1, List.of()),
    UR("尿素", CZCE, DAY_TIME_1, List.of()),
    AP("苹果", CZCE, DAY_TIME_1, List.of()),
    RI("早稻", CZCE, DAY_TIME_1, List.of()),
    JR("粳稻", CZCE, DAY_TIME_1, List.of()),
    PM("普麦", CZCE, DAY_TIME_1, List.of()),
    WH("强麦", CZCE, DAY_TIME_1, List.of()),
    SF("硅铁", CZCE, DAY_TIME_1, List.of()),
    SM("锰硅", CZCE, DAY_TIME_1, List.of()),
    CJ("红枣", CZCE, DAY_TIME_1, List.of()),
    PK("花生", CZCE, DAY_TIME_1, List.of()),
    RS("油菜籽", CZCE, DAY_TIME_1, List.of()),
    PX("对二甲苯", CZCE, DAY_TIME_1, List.of()),


    a("豆一", DCE, DAY_TIME_1, NIGHT_TIME_1),
    b("豆二", DCE, DAY_TIME_1, NIGHT_TIME_1),
    c("玉米", DCE, DAY_TIME_1, NIGHT_TIME_1),
    j("焦炭", DCE, DAY_TIME_1, NIGHT_TIME_1),
    l("塑料", DCE, DAY_TIME_1, NIGHT_TIME_1),
    m("豆粕", DCE, DAY_TIME_1, NIGHT_TIME_1),
    y("豆油", DCE, DAY_TIME_1, NIGHT_TIME_1),
    i("铁矿石", DCE, DAY_TIME_1, NIGHT_TIME_1),
    p("棕榈油", DCE, DAY_TIME_1, NIGHT_TIME_1),
    rr("粳米", DCE, DAY_TIME_1, NIGHT_TIME_1),
    cs("淀粉", DCE, DAY_TIME_1, NIGHT_TIME_1),
    jm("焦煤", DCE, DAY_TIME_1, NIGHT_TIME_1),
    pp("聚丙烯", DCE, DAY_TIME_1, NIGHT_TIME_1),
    eg("乙二醇", DCE, DAY_TIME_1, NIGHT_TIME_1),
    pg("液化气", DCE, DAY_TIME_1, NIGHT_TIME_1),
    eb("苯乙烯", DCE, DAY_TIME_1, NIGHT_TIME_1),
    v("聚氯乙烯", DCE, DAY_TIME_1, NIGHT_TIME_1),

    jd("鸡蛋", DCE, DAY_TIME_1, List.of()),
    fb("纤板", DCE, DAY_TIME_1, List.of()),
    bb("胶板", DCE, DAY_TIME_1, List.of()),
    lh("生猪", DCE, DAY_TIME_1, List.of()),
    lg("原木", DCE, DAY_TIME_1, List.of()),


    br("BR橡胶", SHFE, DAY_TIME_1, NIGHT_TIME_1),
    rb("螺纹钢", SHFE, DAY_TIME_1, NIGHT_TIME_1),
    ru("橡胶", SHFE, DAY_TIME_1, NIGHT_TIME_1),
    fu("燃油", SHFE, DAY_TIME_1, NIGHT_TIME_1),
    bu("沥青", SHFE, DAY_TIME_1, NIGHT_TIME_1),
    sp("纸浆", SHFE, DAY_TIME_1, NIGHT_TIME_1),
    hc("热卷", SHFE, DAY_TIME_1, NIGHT_TIME_1),

    al("沪铝", SHFE, DAY_TIME_1, NIGHT_TIME_2),
    zn("沪锌", SHFE, DAY_TIME_1, NIGHT_TIME_2),
    cu("沪铜", SHFE, DAY_TIME_1, NIGHT_TIME_2),
    ni("沪镍", SHFE, DAY_TIME_1, NIGHT_TIME_2),
    sn("沪锡", SHFE, DAY_TIME_1, NIGHT_TIME_2),
    pb("沪铅", SHFE, DAY_TIME_1, NIGHT_TIME_2),
    ss("不锈钢", SHFE, DAY_TIME_1, NIGHT_TIME_2),
    ad("铝合金", SHFE, DAY_TIME_1, NIGHT_TIME_2),
    ao("氧化铝", SHFE, DAY_TIME_1, NIGHT_TIME_2),

    au("黄金", SHFE, DAY_TIME_1, NIGHT_TIME_3),
    ag("白银", SHFE, DAY_TIME_1, NIGHT_TIME_3),

    wr("线材", SHFE, DAY_TIME_1, List.of()),
    op("胶版印刷纸", SHFE, DAY_TIME_1, List.of()),


    lu("低硫油", INE, DAY_TIME_1, NIGHT_TIME_1),
    nr("20号胶", INE, DAY_TIME_1, NIGHT_TIME_1),

    bc("国际铜", INE, DAY_TIME_1, NIGHT_TIME_2),

    sc("原油", INE, DAY_TIME_1, NIGHT_TIME_3),

    ec("集运欧线", INE, DAY_TIME_1, List.of()),


    lc("碳酸锂", GFEX, DAY_TIME_4, List.of()),
    si("工业硅", GFEX, DAY_TIME_4, List.of()),
    ps("多晶硅", GFEX, DAY_TIME_4, List.of()),


    IF("沪深300股指期货", CFFEX, DAY_TIME_2, List.of()),
    IH("上证50股指期货", CFFEX, DAY_TIME_2, List.of()),
    IC("中证500股指期货", CFFEX, DAY_TIME_2, List.of()),
    IM("中证1000股指期货", CFFEX, DAY_TIME_2, List.of()),

    TS("二债", CFFEX, DAY_TIME_3, List.of()),
    TF("五债", CFFEX, DAY_TIME_3, List.of()),
    T("十债", CFFEX, DAY_TIME_3, List.of()),
    TL("三十债", CFFEX, DAY_TIME_3, List.of()),
    ;

    public final String fullName;
    public final Exchange exchange;
    public final List<TradeDuration> dayTime;
    public final List<TradeDuration> nightTime;
    public final double longMarginRatio = 0.05D;
    public final double shortMarginRatio = 0.05D;

    public static Optional<CtpFuturesProduct> of(String name) {
        for (CtpFuturesProduct value : values()) {
            if (value.name().equals(name)) {
                return Optional.of(value);
            }
        }
        return Optional.empty();
    }
}
