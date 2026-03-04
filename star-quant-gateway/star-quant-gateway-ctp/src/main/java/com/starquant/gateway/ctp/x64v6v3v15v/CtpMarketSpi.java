package com.starquant.gateway.ctp.x64v6v3v15v;

import com.starquant.core.IContract;
import com.starquant.core.constant.ConnectionState;
import com.starquant.core.constant.DateTimeConstant;
import com.starquant.core.contract.ContractManager;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Tick;
import com.starquant.gateway.ctp.CtpGatewaySettings;
import lombok.extern.slf4j.Slf4j;
import xyz.redtorch.gateway.ctp.x64v6v3v15v.api.*;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class CtpMarketSpi extends CThostFtdcMdSpi {

    private final CtpGatewayAdapter gateway;
    private final String gatewayId;
    private final String logInfo;
    private final CtpGatewaySettings settings;
    private boolean loginStatus;
    private CThostFtdcMdApi cThostFtdcMdApi;
    private ExecutorService executorService;
    private LocalDate tradingDay;
    private final ConcurrentHashMap<String, Set<String>> subscribedSymbolMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Tick> lastTickMap = new ConcurrentHashMap<>();
    private volatile long lastUpdateTickTime = System.currentTimeMillis();

    public CtpMarketSpi(CtpGatewayAdapter gateway) {
        this.gateway = gateway;
        this.gatewayId = gateway.gatewayId();
        this.logInfo = gateway.logInfo;
        this.settings = gateway.settings;
    }

    public boolean isConnected() {
        return ConnectionState.CONNECTED == gateway.getState() && loginStatus;
    }

    private void login() {
        try {
            CThostFtdcReqUserLoginField userLoginField = new CThostFtdcReqUserLoginField();
            userLoginField.setBrokerID(settings.getBrokerId());
            userLoginField.setUserID(settings.getUserId());
            userLoginField.setPassword(settings.getPassword());
            int ret = cThostFtdcMdApi.ReqUserLogin(userLoginField, 0);
            log.info("{} 开始登录 {} 状态 {}", logInfo, settings.getBrokerId(), ret);
        } catch (Throwable t) {
            log.error("{} 登录异常", logInfo, t);
        }
    }

    private void releaseApi() {
        CThostFtdcMdApi releaseMdApi = cThostFtdcMdApi;
        cThostFtdcMdApi = null;
        executorService.execute(() -> {
            try {
                log.warn("{} 异步释放启动", logInfo);
                releaseMdApi.RegisterSpi(null);
                releaseMdApi.Release();
                log.warn("{} 异步释放完成", logInfo);
            } catch (Throwable t) {
                log.error("{} 异步释放发生异常", logInfo, t);
            }
        });
    }

    public void connect() {
        if (isConnected() || ConnectionState.CONNECTING == gateway.getState()) {
            return;
        }
        if (ConnectionState.CONNECTED == gateway.getState()) {
            login();
            return;
        }
        gateway.setState(ConnectionState.CONNECTING);
        loginStatus = false;
        log.info("{} 实例初始化, 版本号: {}", logInfo, CThostFtdcMdApi.GetApiVersion());
        File tempFile;
        try {
            tempFile = gateway.flowTempFile("jctpv6v3v15x64api");
        } catch (IOException e) {
            log.error("{} 创建临时文件夹失败", logInfo, e);
            return;
        }
        log.info("{} 使用临时文件夹: {}", logInfo, tempFile.getParentFile().getAbsolutePath());
        executorService = Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("virtual-ctp-market").factory());
        if (Objects.nonNull(cThostFtdcMdApi)) {
            log.warn("{} 检测到旧实例, 准备释放", logInfo);
            releaseApi();
        }
        executorService.execute(() -> {
            try {
                String mdHost = gateway.bestEndpoint(settings.getHosts());
                int mdPort = settings.getMdPort();
                String name = settings.getBrokerName();
                log.info("{} 使用 {} {}:{} 连接行情网关", logInfo, name, mdHost, mdPort);
                cThostFtdcMdApi = CThostFtdcMdApi.CreateFtdcMdApi(tempFile.getAbsolutePath());
                cThostFtdcMdApi.RegisterSpi(this);
                cThostFtdcMdApi.RegisterFront("tcp://" + mdHost + ":" + mdPort);
                cThostFtdcMdApi.Init();
            } catch (Throwable t) {
                log.error("{} 连接线程异常", logInfo, t);
            }
        });
        executorService.execute(() -> {
            try {
                Thread.sleep(settings.getTimeout());
                if (!isConnected()) {
                    log.error("{} 连接超时, 尝试断开", logInfo);
                    gateway.disconnect();
                }
            } catch (Throwable t) {
                log.error("{} 连接超时线程异常", logInfo, t);
            }
        });
    }

    public void disconnect() {
        if (Objects.isNull(cThostFtdcMdApi)) {
            log.warn("{} 实例不存在,无需关闭释放", logInfo);
            return;
        }
        if (ConnectionState.DISCONNECTING == gateway.getState()) {
            log.warn("{} 实例连接断开中...", logInfo);
            return;
        }
        if (ConnectionState.DISCONNECTED == gateway.getState()) {
            log.warn("{} 实例连接已断开", logInfo);
            return;
        }
        log.warn("{} 实例开始关闭并释放", logInfo);
        gateway.setState(ConnectionState.DISCONNECTING);
        loginStatus = false;
        releaseApi();
        gateway.setState(ConnectionState.DISCONNECTED);
        log.warn("{} 实例已关闭并释放", logInfo);
        executorService.close();
    }

    @Override
    public void OnFrontConnected() {
        log.info("{} 前置机已连接", logInfo);
        gateway.setState(ConnectionState.CONNECTED);
        login();
    }

    @Override
    public void OnFrontDisconnected(int nReason) {
        log.warn("{} 前置机已断开, 原因: {}", logInfo, nReason);
        gateway.disconnect();
    }

    @Override
    public void OnRspUserLogin(CThostFtdcRspUserLoginField pRspUserLogin, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            if (pRspInfo.getErrorID() == 0) {
                String tradingDayStr = pRspUserLogin.getTradingDay();
                log.info("{} {} 登录成功: 交易日={} BrokerID={} UserID={} SystemName={}" +
                        " FrontID={} SessionID={} MaxOrderRef={}" +
                        " SHFETime={} DCETime={} CZCETime={} FFEXTime={} INETime={}",
                    logInfo, pRspUserLogin.getLoginTime(), tradingDayStr,
                    pRspUserLogin.getBrokerID(), pRspUserLogin.getUserID(),
                    pRspUserLogin.getSystemName(), pRspUserLogin.getFrontID(),
                    pRspUserLogin.getSessionID(), pRspUserLogin.getMaxOrderRef(),
                    pRspUserLogin.getSHFETime(), pRspUserLogin.getDCETime(),
                    pRspUserLogin.getCZCETime(), pRspUserLogin.getFFEXTime(),
                    pRspUserLogin.getINETime()
                );
                if (Objects.isNull(tradingDayStr) || tradingDayStr.isEmpty()) {
                    log.warn("{} 没有交易日信息，很可能是由于不在交易时段，将主动断开", logInfo);
                    disconnect();
                    return;
                }
                tradingDay = LocalDate.parse(tradingDayStr, DateTimeConstant.D_FORMAT_INT_FORMATTER);
                // 修改登录状态为true
                loginStatus = true;
                for (String symbol : gateway.gateway().getSubscribedContracts()) {
                    ContractManager.getOptional(symbol, gateway.channel()).ifPresent(c -> {
                        c.subscribe(gatewayId);
                        for (IContract member : c.members()) {
                            Set<String> set = subscribedSymbolMap.get(member.symbol());
                            if (Objects.isNull(set)) {
                                set = new HashSet<>();
                            }
                            set.add(member.symbol());
                            set.add(symbol);
                            subscribedSymbolMap.put(member.symbol(), set);
                        }
                    });
                }
            } else {
                log.warn("{} 登录回报错误 错误ID={}, 错误信息={}", logInfo, pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
            }
        } catch (Throwable t) {
            log.error("{} 处理登录回报异常", logInfo, t);
        }
    }

    @Override
    public void OnRspUserLogout(CThostFtdcUserLogoutField pUserLogout, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            if (pRspInfo.getErrorID() == 0) {
                log.warn("{} 登出正常 {} : brokerId={}", logInfo, nRequestID, pUserLogout.getBrokerID());
            } else {
                log.error("{} 登出错误 {} : 错误ID={}, 错误信息={}", logInfo, nRequestID,
                    pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
            }
        } catch (Throwable t) {
            log.error("{} {} 处理登出回报异常", logInfo, nRequestID, t);
        }
        this.loginStatus = false;
    }

    @Override
    public void OnRspError(CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        if (pRspInfo != null) {
            log.error("{} 错误回报 {} : 错误ID={}, 错误信息={}", logInfo, nRequestID,
                pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
        } else {
            log.error("{} 错误回报 {} : 不存在错误回报信息", logInfo, nRequestID);
        }
    }

    public boolean subscribe(String symbol) {
        log.info("{} 开始订阅合约: {}", logInfo, symbol);
        if (isConnected()) {
            try {
                cThostFtdcMdApi.SubscribeMarketData(new String[]{symbol}, 1);
            } catch (Throwable t) {
                log.error("{} 订阅行情异常, 合约代码: {}", logInfo, symbol, t);
                return false;
            }
            return true;
        } else {
            log.warn("{} 无法订阅行情, 行情服务器尚未连接成功, 合约代码: {}", logInfo, symbol);
            return false;
        }
    }

    public boolean unsubscribe(String symbol) {
        log.info("{} 开始退订合约: {}", logInfo, symbol);
        if (isConnected()) {
            try {
                cThostFtdcMdApi.UnSubscribeMarketData(new String[]{symbol}, 1);
            } catch (Throwable t) {
                log.error("{} 行情退订异常, 合约代码: {}", logInfo, symbol, t);
                return false;
            }
            return true;
        } else {
            log.warn("{} 行情退订无效, 行情服务器尚未连接成功, 合约代码: {}", logInfo, symbol);
            return false;
        }
    }

    @Override
    public void OnRspSubMarketData(CThostFtdcSpecificInstrumentField pSpecificInstrument, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        if (pRspInfo != null) {
            if (pRspInfo.getErrorID() == 0) {
                if (pSpecificInstrument != null) {
                    log.debug("{} 订阅合约成功: {}", logInfo, pSpecificInstrument.getInstrumentID());
                } else {
                    log.error("{} 订阅合约成功, 不存在合约信息", logInfo);
                }
            } else {
                log.error("{} 订阅合约失败: 错误ID={}, 错误信息={}", logInfo, pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
            }
        } else {
            log.info("{} 订阅回报, 不存在回报信息", logInfo);
        }
    }

    @Override
    public void OnRspUnSubMarketData(CThostFtdcSpecificInstrumentField pSpecificInstrument, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        if (pRspInfo != null) {
            if (pRspInfo.getErrorID() == 0) {
                if (pSpecificInstrument != null) {
                    log.debug("{} 退订合约成功: {}", logInfo, pSpecificInstrument.getInstrumentID());
                } else {
                    log.error("{} 退订合约成功, 不存在合约信息", logInfo);
                }
            } else {
                log.error("{} 退订合约失败: 错误ID={}, 错误信息={}", logInfo, pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
            }
        } else {
            log.info("{} 退订回报, 不存在回报信息", logInfo);
        }
    }

    @Override
    public void OnRtnDepthMarketData(CThostFtdcDepthMarketDataField pDepthMarketData) {
        lastUpdateTickTime = System.currentTimeMillis();
        if (pDepthMarketData == null) {
            log.warn("{} 收到行情数据为空", logInfo);
            return;
        }
        try {
            String symbol = pDepthMarketData.getInstrumentID();
            LocalDate actionDay = LocalDate.parse(pDepthMarketData.getActionDay(), DateTimeConstant.D_FORMAT_INT_FORMATTER);
            int updateMill = pDepthMarketData.getUpdateMillisec();
            LocalTime actionTime = LocalTime.parse(pDepthMarketData.getUpdateTime(), DateTimeConstant.T_FORMAT_FORMATTER).withNano(updateMill * 1000000);
            long actionTimestamp = LocalDateTime.of(actionDay, actionTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            String tradingDayStr = pDepthMarketData.getTradingDay();
            if (Objects.nonNull(tradingDayStr)) {
                tradingDay = LocalDate.parse(tradingDayStr, DateTimeConstant.D_FORMAT_INT_FORMATTER);
            }
            double volume = pDepthMarketData.getVolume();    // 该成交量为当日累计值
            double turnover = pDepthMarketData.getTurnover();    // 该金额为当日累计值
            double openInterest = pDepthMarketData.getOpenInterest(); // 该持仓量为当日累计
            double volumeDelta = 0;
            double turnoverDelta = 0, openInterestDelta = 0;
            Tick lastTick = lastTick(symbol).orElse(null);
            if (Objects.nonNull(lastTick)) {
                volumeDelta = Math.max(0, volume - lastTick.volume());
                turnoverDelta = turnover - lastTick.turnover();
                openInterestDelta = openInterest - lastTick.openInterest();
            }
            double preClosePrice = pDepthMarketData.getPreClosePrice();
            double preSettlementPrice = pDepthMarketData.getPreSettlementPrice();
            double lastPrice = pDepthMarketData.getLastPrice();
            double upperLimit = pDepthMarketData.getUpperLimitPrice();
            double lowerLimit = pDepthMarketData.getLowerLimitPrice();
            double avgPrice = pDepthMarketData.getAveragePrice();
            double settlePrice = pDepthMarketData.getSettlementPrice();

            Tick.TickBuilder builder = Tick.builder().gatewayId(gatewayId)
                .gatewayChannel(gateway.channel())
                .quoteSymbol(symbol)
                .tradingSymbol(symbol)
                .systemTimestamp(lastUpdateTickTime)
                .actionTimestamp(actionTimestamp)
                .actionTime(actionTime)
                .actionDay(actionDay)
                .tradingDay(tradingDay)
                .lastPrice(lastPrice)
                .upperLimit(upperLimit)
                .lowerLimit(lowerLimit)
                .avgPrice(isReasonable(upperLimit, lowerLimit, avgPrice) ? avgPrice : preClosePrice)
                .settlePrice(isReasonable(upperLimit, lowerLimit, settlePrice) ? settlePrice : preSettlementPrice)
                .volume(volume)
                .volumeDelta(volumeDelta)
                .turnover(turnover)
                .turnoverDelta(turnoverDelta)
                .openInterest(openInterest)
                .openInterestDelta(openInterestDelta)
                .preOpenInterest(pDepthMarketData.getPreOpenInterest())
                .preClosePrice(preClosePrice)
                .preSettlePrice(preSettlementPrice)
                .bidPrice(List.of(
                    fixedNumber(pDepthMarketData.getBidPrice1()),
                    fixedNumber(pDepthMarketData.getBidPrice2()),
                    fixedNumber(pDepthMarketData.getBidPrice3()),
                    fixedNumber(pDepthMarketData.getBidPrice4()),
                    fixedNumber(pDepthMarketData.getBidPrice5())
                ))
                .bidVolume(List.of(
                    pDepthMarketData.getBidVolume1(),
                    pDepthMarketData.getBidVolume2(),
                    pDepthMarketData.getBidVolume3(),
                    pDepthMarketData.getBidVolume4(),
                    pDepthMarketData.getBidVolume5()
                ))
                .askPrice(List.of(
                    fixedNumber(pDepthMarketData.getAskPrice1()),
                    fixedNumber(pDepthMarketData.getAskPrice2()),
                    fixedNumber(pDepthMarketData.getAskPrice3()),
                    fixedNumber(pDepthMarketData.getAskPrice4()),
                    fixedNumber(pDepthMarketData.getAskPrice5())
                ))
                .askVolume(List.of(
                    pDepthMarketData.getAskVolume1(),
                    pDepthMarketData.getAskVolume2(),
                    pDepthMarketData.getAskVolume3(),
                    pDepthMarketData.getAskVolume4(),
                    pDepthMarketData.getAskVolume5()
                ));
            ContractManager.getOptional(symbol, gateway.channel()).ifPresent(p -> {
                Contract contract = p.contract();
                builder.quoteSymbol(contract.quoteSymbol())
                    .exchange(contract.exchange())
                    .productClass(contract.productClass())
                    .currency(contract.currency())
                    .lastTradeDate(contract.lastTradeDate())
                    .openDate(contract.openDate().atTime(contract.exchange().openTime))
                    .priceTick(contract.priceTick());
            });
            Tick tick = builder.build();
            lastTickMap.put(symbol, tick);
            if (log.isTraceEnabled()) {
                log.trace("{} 行情数据转Tick {}", logInfo, tick);
            }
            Optional.ofNullable(subscribedSymbolMap.get(symbol)).ifPresent(p -> {
                for (String s : p) {
                    ContractManager.getOptional(s, gateway.channel()).ifPresent(c -> c.onTick(tick));
                }
            });
        } catch (Throwable t) {
            log.error("{} 行情推送解析异常", logInfo, t);
        }
    }

    public boolean isActive() {
        return System.currentTimeMillis() - lastUpdateTickTime < 1000;
    }

    public Optional<Tick> lastTick(String symbol) {
        return Optional.ofNullable(lastTickMap.get(symbol));
    }

    private boolean isReasonable(double upperLimit, double lowerLimit, double actual) {
        return upperLimit >= actual && actual >= lowerLimit;
    }

    private Double fixedNumber(double v) {
        if (v == 0D || v == Double.MAX_VALUE) {
            return Double.NaN;
        }
        return v;
    }
}
