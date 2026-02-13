package com.starquant.gateway.ctp.x64v6v3v15v;

import com.starquant.core.constant.*;
import xyz.redtorch.gateway.ctp.x64v6v3v15v.api.jctpv6v3v15x64apiConstants;

import java.util.HashMap;
import java.util.Map;

public class CtpConstant {

    public static final Map<Character, ProductClass> productTypeMap = new HashMap<>() {{
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PC_Futures, ProductClass.FUTURES);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PC_Options, ProductClass.OPTION);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PC_Combination, ProductClass.COMBINATION);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PC_Spot, ProductClass.SPOT);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PC_EFP, ProductClass.EFP);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PC_SpotOption, ProductClass.SPOT_OPTION);
    }};

    public static final Map<Character, OptionsType> optionsTypeMap = new HashMap<>() {{
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_CP_CallOptions, OptionsType.CALL);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_CP_PutOptions, OptionsType.PUT);
    }};

    public static final Map<Character, CombinationType> combinationTypeMap = new HashMap<>() {{
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_COMBT_Future, CombinationType.Future);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_COMBT_BUL, CombinationType.BUL);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_COMBT_BER, CombinationType.BER);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_COMBT_STD, CombinationType.STD);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_COMBT_STG, CombinationType.STG);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_COMBT_PRT, CombinationType.PRT);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_COMBT_CLD, CombinationType.CLD);
    }};

    public static final Map<Character, InstLifePhase> instLifePhaseMap = new HashMap<>() {{
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_IP_NotStart, InstLifePhase.NotStart);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_IP_Started, InstLifePhase.Started);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_IP_Pause, InstLifePhase.Pause);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_IP_Expired, InstLifePhase.Expired);
    }};

    public static final Map<Character, PositionDirection> positionDirectionMap = new HashMap<>() {{
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PD_Net, PositionDirection.PD_Net);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PD_Long, PositionDirection.PD_Long);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PD_Short, PositionDirection.PD_Short);
    }};

    public static final Map<Character, OrderStatus> orderStatusMap = new HashMap<>() {{
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_OST_Unknown, OrderStatus.OS_Unknown);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_OST_AllTraded, OrderStatus.OS_AllTraded);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_OST_PartTradedQueueing, OrderStatus.OS_PartTradedQueueing);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_OST_PartTradedNotQueueing, OrderStatus.OS_PartTradedNotQueueing);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_OST_NoTradeQueueing, OrderStatus.OS_NoTradeQueueing);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_OST_NoTradeNotQueueing, OrderStatus.OS_NoTradeNotQueueing);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_OST_Canceled, OrderStatus.OS_Canceled);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_OST_NotTouched, OrderStatus.OS_NotTouched);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_OST_Touched, OrderStatus.OS_Touched);
    }};

    public static final Map<Character, TradeType> tradeTypeMap = new HashMap<>() {{
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_TRDT_SplitCombination, TradeType.TT_SplitCombination);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_TRDT_Common, TradeType.TT_Common);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_TRDT_OptionsExecution, TradeType.TT_OptionsExecution);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_TRDT_OTC, TradeType.TT_OTC);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_TRDT_EFPDerived, TradeType.TT_EFPDerived);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_TRDT_CombinationDerived, TradeType.TT_CombinationDerived);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_TRDT_BlockTrade, TradeType.TT_BlockTrade);
    }};

    public static final Map<Character, PriceSource> priceSourceMap = new HashMap<>() {{
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PSRC_LastPrice, PriceSource.PSRC_LastPrice);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PSRC_Buy, PriceSource.PSRC_Buy);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PSRC_Sell, PriceSource.PSRC_Sell);
        put(jctpv6v3v15x64apiConstants.THOST_FTDC_PSRC_OTC, PriceSource.PSRC_OTC);
    }};

    public static final Map<Character, Exchange> exchangeMap = new HashMap<>();
    public static final Map<Exchange, Character> exchangeMapReverse = new HashMap<>();

    public static final Map<Character, Direction> directionMap = new HashMap<>();
    public static final Map<Direction, Character> directionMapReverse = new HashMap<>();

    public static final Map<Character, OffsetFlag> offsetFlagMap = new HashMap<>();
    public static final Map<OffsetFlag, Character> offsetFlagMapReverse = new HashMap<>();

    public static final Map<String, HedgeFlag> hedgeFlagMap = new HashMap<>();
    public static final Map<HedgeFlag, String> hedgeFlagMapReverse = new HashMap<>();

    public static final Map<Character, ContingentCondition> contingentConditionMap = new HashMap<>();
    public static final Map<ContingentCondition, Character> contingentConditionMapReverse = new HashMap<>();

    public static final Map<Character, TimeCondition> timeConditionMap = new HashMap<>();
    public static final Map<TimeCondition, Character> timeConditionMapReverse = new HashMap<>();

    public static final Map<Character, VolumeCondition> volumeConditionMap = new HashMap<>();
    public static final Map<VolumeCondition, Character> volumeConditionMapReverse = new HashMap<>();

    public static final Map<Character, OrderPriceType> orderPriceTypeMap = new HashMap<>();
    public static final Map<OrderPriceType, Character> orderPriceTypeMapReverse = new HashMap<>();

    public static final Map<Character, ForceCloseReason> forceCloseReasonMap = new HashMap<>();
    public static final Map<ForceCloseReason, Character> forceCloseReasonMapReverse = new HashMap<>();

    static {
        exchangeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_EIDT_SHFE, Exchange.SHFE);
        exchangeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_EIDT_CZCE, Exchange.CZCE);
        exchangeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_EIDT_DCE, Exchange.DCE);
        exchangeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_EIDT_CFFEX, Exchange.CFFEX);
        exchangeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_EIDT_INE, Exchange.INE);
        exchangeMap.forEach((k, v) -> exchangeMapReverse.put(v, k));

        directionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_D_Buy, Direction.D_Buy);
        directionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_D_Sell, Direction.D_Sell);
        directionMap.forEach((k, v) -> directionMapReverse.put(v, k));

        offsetFlagMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OF_Open, OffsetFlag.OF_Open);
        offsetFlagMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OF_Close, OffsetFlag.OF_Close);
        offsetFlagMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OF_ForceClose, OffsetFlag.OF_ForceClose);
        offsetFlagMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OF_CloseToday, OffsetFlag.OF_CloseToday);
        offsetFlagMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OF_CloseYesterday, OffsetFlag.OF_CloseYesterday);
        offsetFlagMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OF_ForceOff, OffsetFlag.OF_ForceOff);
        offsetFlagMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OF_LocalForceClose, OffsetFlag.OF_LocalForceClose);
        offsetFlagMap.forEach((k, v) -> offsetFlagMapReverse.put(v, k));

        hedgeFlagMap.put(String.valueOf(jctpv6v3v15x64apiConstants.THOST_FTDC_HF_Arbitrage), HedgeFlag.HF_Arbitrage);
        hedgeFlagMap.put(String.valueOf(jctpv6v3v15x64apiConstants.THOST_FTDC_HF_Hedge), HedgeFlag.HF_Hedge);
        hedgeFlagMap.put(String.valueOf(jctpv6v3v15x64apiConstants.THOST_FTDC_HF_MarketMaker), HedgeFlag.HF_MarketMaker);
        hedgeFlagMap.put(String.valueOf(jctpv6v3v15x64apiConstants.THOST_FTDC_HF_Speculation), HedgeFlag.HF_Speculation);
        hedgeFlagMap.put(String.valueOf(jctpv6v3v15x64apiConstants.THOST_FTDC_HF_SpecHedge), HedgeFlag.HF_SpecHedge);
        hedgeFlagMap.put(String.valueOf(jctpv6v3v15x64apiConstants.THOST_FTDC_HF_HedgeSpec), HedgeFlag.HF_HedgeSpec);
        hedgeFlagMap.forEach((k, v) -> hedgeFlagMapReverse.put(v, k));

        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_Immediately, ContingentCondition.CC_Immediately);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_Touch, ContingentCondition.CC_Touch);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_TouchProfit, ContingentCondition.CC_TouchProfit);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_ParkedOrder, ContingentCondition.CC_ParkedOrder);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_LastPriceGreaterThanStopPrice, ContingentCondition.CC_LastPriceGreaterThanStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_LastPriceGreaterEqualStopPrice, ContingentCondition.CC_LastPriceGreaterEqualStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_LastPriceLesserThanStopPrice, ContingentCondition.CC_LastPriceLesserThanStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_LastPriceLesserEqualStopPrice, ContingentCondition.CC_LastPriceLesserEqualStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_AskPriceGreaterThanStopPrice, ContingentCondition.CC_AskPriceGreaterThanStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_AskPriceGreaterEqualStopPrice, ContingentCondition.CC_AskPriceGreaterEqualStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_AskPriceLesserThanStopPrice, ContingentCondition.CC_AskPriceLesserThanStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_AskPriceLesserEqualStopPrice, ContingentCondition.CC_AskPriceLesserEqualStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_BidPriceGreaterThanStopPrice, ContingentCondition.CC_BidPriceGreaterThanStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_BidPriceGreaterEqualStopPrice, ContingentCondition.CC_BidPriceGreaterEqualStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_BidPriceLesserThanStopPrice, ContingentCondition.CC_BidPriceLesserThanStopPrice);
        contingentConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_CC_BidPriceLesserEqualStopPrice, ContingentCondition.CC_BidPriceLesserEqualStopPrice);
        contingentConditionMap.forEach((k, v) -> contingentConditionMapReverse.put(v, k));

        timeConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_TC_IOC, TimeCondition.TC_IOC);
        timeConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_TC_GFS, TimeCondition.TC_GFS);
        timeConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_TC_GFD, TimeCondition.TC_GFD);
        timeConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_TC_GTD, TimeCondition.TC_GTD);
        timeConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_TC_GTC, TimeCondition.TC_GTC);
        timeConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_TC_GFA, TimeCondition.TC_GFA);
        timeConditionMap.forEach((k, v) -> timeConditionMapReverse.put(v, k));

        volumeConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_VC_AV, VolumeCondition.VC_AV);
        volumeConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_VC_MV, VolumeCondition.VC_MV);
        volumeConditionMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_VC_CV, VolumeCondition.VC_CV);
        volumeConditionMap.forEach((k, v) -> volumeConditionMapReverse.put(v, k));

        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_AnyPrice, OrderPriceType.OPT_AnyPrice);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_LimitPrice, OrderPriceType.OPT_LimitPrice);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_BestPrice, OrderPriceType.OPT_BestPrice);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_LastPrice, OrderPriceType.OPT_LastPrice);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_LastPricePlusOneTicks, OrderPriceType.OPT_LastPricePlusOneTicks);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_LastPricePlusTwoTicks, OrderPriceType.OPT_LastPricePlusTwoTicks);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_LastPricePlusThreeTicks, OrderPriceType.OPT_LastPricePlusThreeTicks);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_AskPrice1, OrderPriceType.OPT_AskPrice1);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_AskPrice1PlusOneTicks, OrderPriceType.OPT_AskPrice1PlusOneTicks);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_AskPrice1PlusTwoTicks, OrderPriceType.OPT_AskPrice1PlusTwoTicks);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_AskPrice1PlusThreeTicks, OrderPriceType.OPT_AskPrice1PlusThreeTicks);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_BidPrice1, OrderPriceType.OPT_BidPrice1);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_BidPrice1PlusOneTicks, OrderPriceType.OPT_BidPrice1PlusOneTicks);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_BidPrice1PlusTwoTicks, OrderPriceType.OPT_BidPrice1PlusTwoTicks);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_BidPrice1PlusThreeTicks, OrderPriceType.OPT_BidPrice1PlusThreeTicks);
        orderPriceTypeMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_OPT_FiveLevelPrice, OrderPriceType.OPT_FiveLevelPrice);
        orderPriceTypeMap.forEach((k, v) -> orderPriceTypeMapReverse.put(v, k));

        forceCloseReasonMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_FCC_NotForceClose, ForceCloseReason.FCR_NotForceClose);
        forceCloseReasonMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_FCC_LackDeposit, ForceCloseReason.FCR_LackDeposit);
        forceCloseReasonMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_FCC_ClientOverPositionLimit, ForceCloseReason.FCR_ClientOverPositionLimit);
        forceCloseReasonMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_FCC_MemberOverPositionLimit, ForceCloseReason.FCR_MemberOverPositionLimit);
        forceCloseReasonMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_FCC_NotMultiple, ForceCloseReason.FCR_NotMultiple);
        forceCloseReasonMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_FCC_Violation, ForceCloseReason.FCR_Violation);
        forceCloseReasonMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_FCC_Other, ForceCloseReason.FCR_Other);
        forceCloseReasonMap.put(jctpv6v3v15x64apiConstants.THOST_FTDC_FCC_PersonDeliv, ForceCloseReason.FCR_PersonDeliver);
        forceCloseReasonMap.forEach((k, v) -> forceCloseReasonMapReverse.put(v, k));
    }
}
