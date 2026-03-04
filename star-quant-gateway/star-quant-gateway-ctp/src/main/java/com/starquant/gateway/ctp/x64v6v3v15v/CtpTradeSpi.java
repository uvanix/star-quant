package com.starquant.gateway.ctp.x64v6v3v15v;

import com.starquant.core.IContract;
import com.starquant.core.constant.Currency;
import com.starquant.core.constant.*;
import com.starquant.core.contract.ContractManager;
import com.starquant.core.contract.ProductManager;
import com.starquant.core.model.*;
import com.starquant.gateway.ctp.CtpFuturesProduct;
import com.starquant.gateway.ctp.CtpGatewaySettings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static com.starquant.core.constant.DateTimeConstant.*;

@Slf4j
public class CtpTradeSpi extends CThostFtdcTraderSpi {

    private final CtpGatewayAdapter gateway;
    private final String gatewayId;
    private final String logInfo;
    private final CtpGatewaySettings settings;
    private boolean loginStatus;
    private final AtomicInteger loginFailed = new AtomicInteger();
    private final AtomicBoolean investorNameQueried = new AtomicBoolean();
    private final AtomicBoolean instrumentQueried = new AtomicBoolean();
    private final AtomicInteger dataLoaded = new AtomicInteger();
    private final AtomicInteger reqId = new AtomicInteger(); // 操作请求编号
    private CThostFtdcTraderApi cThostFtdcTraderApi;
    private ExecutorService executorService;
    private int frontId = 0; // 前置机编号
    private int sessionId = 0; // 会话编号
    private LocalDate tradingDay;
    private final Queue<String> commissionQueue = new LinkedBlockingQueue<>();
    private final Map<String, Contract> contractMap = new ConcurrentHashMap<>();
    private final Map<Contract, List<Position>> positionLongCacheMap = new HashMap<>();
    private final Map<Contract, List<Position>> positionShortCacheMap = new HashMap<>();
    private Timer accountTimer;
    private Timer positionTimer;
    private Timer commissionTimer;

    public CtpTradeSpi(CtpGatewayAdapter gateway) {
        this.gateway = gateway;
        this.gatewayId = gateway.gatewayId();
        this.logInfo = gateway.logInfo;
        this.settings = gateway.settings;
    }

    public boolean isConnected() {
        return gateway.getState() == ConnectionState.CONNECTED && loginStatus;
    }

    private void reqAuth() {
        if (loginFailed.get() >= 3) {
            log.warn("{} 登录发生错误 {} 次, 不再登录以防被锁", logInfo, loginFailed.get());
            return;
        }
        if (cThostFtdcTraderApi == null) {
            log.warn("{} 发起客户端验证请求错误, 实例不存在", logInfo);
            return;
        }
        try {
            CThostFtdcReqAuthenticateField authenticateField = new CThostFtdcReqAuthenticateField();
            authenticateField.setUserID(settings.getUserId());
            authenticateField.setBrokerID(settings.getBrokerId());
            authenticateField.setAppID(settings.getAppId());
            authenticateField.setAuthCode(settings.getAuthCode());
            authenticateField.setUserProductInfo(settings.getAppId());
            int nReqId = reqId.incrementAndGet();
            int ret = cThostFtdcTraderApi.ReqAuthenticate(authenticateField, nReqId);
            log.info("{} 开始认证 {} 状态 {} 认证信息: BrokerId={} APPID={} AUTH_CODE={} PRODUCT_INFO={}",
                logInfo, nReqId, ret, settings.getBrokerId(),
                settings.getAppId(), settings.getAuthCode(), settings.getAppId());
        } catch (Throwable t) {
            log.error("{} 发起客户端验证异常", logInfo, t);
            gateway.disconnect();
        }
    }

    private void releaseApi() {
        CThostFtdcTraderApi releaseMdApi = cThostFtdcTraderApi;
        cThostFtdcTraderApi = null;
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
        if (isConnected() || gateway.getState() == ConnectionState.CONNECTING) {
            return;
        }
        if (gateway.getState() == ConnectionState.CONNECTED) {
            reqAuth();
            return;
        }
        gateway.setState(ConnectionState.CONNECTING);
        loginStatus = false;
        investorNameQueried.set(false);
        instrumentQueried.set(false);
        dataLoaded.set(0);
        log.info("{} 实例初始化, 版本号: {}", logInfo, CThostFtdcTraderApi.GetApiVersion());
        File tempFile;
        try {
            tempFile = gateway.flowTempFile("jctpv6v3v15x64api");
        } catch (IOException e) {
            log.error("{} 创建临时文件夹失败", logInfo, e);
            return;
        }
        log.info("{} 使用临时文件夹:{}", logInfo, tempFile.getParentFile().getAbsolutePath());
        executorService = Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("virtual-ctp-trade").factory());
        if (Objects.nonNull(cThostFtdcTraderApi)) {
            log.warn("{} 检测到旧实例, 准备释放", logInfo);
            releaseApi();
        }
        executorService.execute(() -> {
            try {
                String tdHost = gateway.bestEndpoint(settings.getHosts());
                int tdPort = settings.getTdPort();
                String name = settings.getBrokerName();
                log.info("{} 使用 {} {}:{} 连接交易网关", logInfo, name, tdHost, tdPort);
                cThostFtdcTraderApi = CThostFtdcTraderApi.CreateFtdcTraderApi(tempFile.getAbsolutePath());
                cThostFtdcTraderApi.RegisterSpi(this);
                cThostFtdcTraderApi.RegisterFront("tcp://" + tdHost + ":" + tdPort);
                cThostFtdcTraderApi.Init();
            } catch (Throwable t) {
                log.error("{} 连接线程异常", logInfo, t);
            }
        });
        executorService.execute(() -> {
            try {
                Thread.sleep(settings.getTimeout());
                if (isConnected()) {
                    return;
                }
                log.error("{} 连接超时, 尝试断开", logInfo);
                gateway.disconnect();
            } catch (Throwable t) {
                log.error("{} 连接超时线程异常", logInfo, t);
            }
        });
    }

    public void disconnect() {
        stopQuery();
        if (Objects.isNull(cThostFtdcTraderApi)) {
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
        investorNameQueried.set(false);
        instrumentQueried.set(false);
        releaseApi();
        gateway.setState(ConnectionState.DISCONNECTED);
        log.warn("{} 实例已关闭并释放", logInfo);
        executorService.close();
    }

    @Override
    public void OnFrontConnected() {
        log.info("{} 前置机已连接", logInfo);
        gateway.setState(ConnectionState.CONNECTED);
        reqAuth();
    }

    @Override
    public void OnFrontDisconnected(int nReason) {
        log.warn("{} 前置机已断开, 原因: {}", logInfo, nReason);
        gateway.disconnect();
    }

    @Override
    public void OnRspAuthenticate(CThostFtdcRspAuthenticateField pRspAuthenticateField, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            if (pRspInfo.getErrorID() == 0) {
                log.info("{} 客户端认证成功 {}", logInfo, nRequestID);
                CThostFtdcReqUserLoginField reqUserLoginField = new CThostFtdcReqUserLoginField();
                reqUserLoginField.setBrokerID(settings.getBrokerId());
                reqUserLoginField.setUserID(settings.getUserId());
                reqUserLoginField.setPassword(settings.getPassword());
                int nReqId = reqId.incrementAndGet();
                int ret = cThostFtdcTraderApi.ReqUserLogin(reqUserLoginField, nReqId);
                log.info("{} 开始登录 {} 状态 {}", logInfo, nReqId, ret);
            } else {
                int cnt = loginFailed.incrementAndGet();
                log.error("{} 客户端验证失败 {} 次数 : {} 错误ID={}, 错误信息={}", logInfo, nRequestID,
                    cnt, pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
            }
        } catch (Throwable t) {
            log.error("{} {} 客户端验证回报处理异常", logInfo, nRequestID, t);
        }
    }

    @Override
    public void OnRspUserLogin(CThostFtdcRspUserLoginField pRspUserLogin, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            if (pRspInfo.getErrorID() == 0) {
                frontId = pRspUserLogin.getFrontID();
                sessionId = pRspUserLogin.getSessionID();
                String tradingDayStr = pRspUserLogin.getTradingDay();
                log.info("{} {} 登录成功: 交易日={} BrokerID={} UserID={} SystemName={}" +
                        " FrontID={} SessionID={} MaxOrderRef={}" +
                        " SHFETime={} DCETime={} CZCETime={} FFEXTime={} INETime={}",
                    logInfo, pRspUserLogin.getLoginTime(), tradingDayStr,
                    pRspUserLogin.getBrokerID(), pRspUserLogin.getUserID(),
                    pRspUserLogin.getSystemName(), frontId,
                    sessionId, pRspUserLogin.getMaxOrderRef(),
                    pRspUserLogin.getSHFETime(), pRspUserLogin.getDCETime(),
                    pRspUserLogin.getCZCETime(), pRspUserLogin.getFFEXTime(),
                    pRspUserLogin.getINETime()
                );
                // 修改登录状态为true
                loginStatus = true;
                loginFailed.set(0);
                tradingDay = LocalDate.parse(tradingDayStr, D_FORMAT_INT_FORMATTER);
                gateway.orderRef.set(Integer.parseInt(pRspUserLogin.getMaxOrderRef().trim()));
                // 确认结算单
                CThostFtdcSettlementInfoConfirmField settlementInfoConfirmField = new CThostFtdcSettlementInfoConfirmField();
                settlementInfoConfirmField.setBrokerID(settings.getBrokerId());
                settlementInfoConfirmField.setInvestorID(settings.getUserId());
                int nReqId = reqId.incrementAndGet();
                int ret = cThostFtdcTraderApi.ReqSettlementInfoConfirm(settlementInfoConfirmField, nReqId);
                log.info("{} 开始确认结算单 {} 状态 {}", logInfo, nReqId, ret);
            } else {
                int cnt = loginFailed.incrementAndGet();
                log.warn("{} 登录回报错误 {} 次数 {} : 错误ID={} 错误信息={}", logInfo, nRequestID,
                    cnt, pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
            }
        } catch (Throwable t) {
            log.error("{} {} 处理登录回报异常", logInfo, nRequestID, t);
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
        loginStatus = false;
    }

    @Override
    public void OnRspError(CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        if (pRspInfo != null) {
            log.error("{} 错误回报 {} : 错误ID={}, 错误信息={}", logInfo, nRequestID,
                pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
            // CTP查询尚未就绪,断开
            if (pRspInfo.getErrorID() == 90) {
                gateway.disconnect();
            }
        } else {
            log.error("{} 错误回报 {} : 不存在错误回报信息", logInfo, nRequestID);
        }
    }

    @Override
    public void OnRspSettlementInfoConfirm(CThostFtdcSettlementInfoConfirmField pSettlementInfoConfirm, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            if (pRspInfo == null) {
                log.warn("{} 结算信息为空 {}", logInfo, nRequestID);
            } else if (pRspInfo.getErrorID() == 0) {
                log.info("{} 结算信息确认完成 {} 确认时间 {} {}", logInfo, nRequestID,
                    pSettlementInfoConfirm.getConfirmDate(), pSettlementInfoConfirm.getConfirmTime());
            } else {
                log.error("{} 结算信息确认出错 {}: 错误ID={}, 错误信息={}", logInfo, nRequestID,
                    pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
                gateway.disconnect();
                return;
            }
            // 防止被限流
            Thread.sleep(1000);
            CThostFtdcQryInvestorField pQryInvestor = new CThostFtdcQryInvestorField();
            pQryInvestor.setInvestorID(settings.getUserId());
            pQryInvestor.setBrokerID(settings.getBrokerId());
            int nReqId = reqId.incrementAndGet();
            int ret = cThostFtdcTraderApi.ReqQryInvestor(pQryInvestor, nReqId);
            log.info("{} 查询投资者信息 {} 状态 {}", logInfo, nReqId, ret);
        } catch (Throwable t) {
            log.error("{} {} 处理结算单确认回报错误", logInfo, nRequestID, t);
            gateway.disconnect();
        }
    }

    @Override
    public void OnRspQryInvestor(CThostFtdcInvestorField pInvestor, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            if (pRspInfo != null && pRspInfo.getErrorID() != 0) {
                log.error("{} 查询投资者信息失败 {} : 错误ID={},错误信息={}", logInfo, nRequestID,
                    pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
                gateway.disconnect();
            } else {
                if (pInvestor != null) {
                    log.info("{} {} 获取到的投资者名为:{}", logInfo, nRequestID, pInvestor.getInvestorName());
                } else {
                    log.error("{} {} 未能获取到投资者名", logInfo, nRequestID);
                }
            }
            if (bIsLast) {
                investorNameQueried.set(true);
                // 防止被限流
                Thread.sleep(1000);
                // 查询所有产品
                CThostFtdcQryProductField cThostFtdcQryProductField = new CThostFtdcQryProductField();
                int nReqId = reqId.incrementAndGet();
                int ret = cThostFtdcTraderApi.ReqQryProduct(cThostFtdcQryProductField, nReqId);
                log.info("{} 开始查询产品信息 {} 状态 {}", logInfo, nReqId, ret);
            }
        } catch (Throwable t) {
            log.error("{} {} 处理查询投资者回报异常", logInfo, nRequestID, t);
            gateway.disconnect();
        }
    }

    @Override
    public void OnRspQryProduct(CThostFtdcProductField pProduct, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            String productId = pProduct.getProductID();
            Exchange exchange = Exchange.of(pProduct.getExchangeID());
            ProductClass productClass = CtpConstant.productTypeMap.getOrDefault(pProduct.getProductClass(), ProductClass.UNKNOWN);
            Product.ProductBuilder product = Product.builder()
                .productId(productId)
                .productName(pProduct.getProductName())
                .exchange(exchange)
                .productClass(productClass)
                .gatewayChannel(gateway.channel())
                .priceTick(pProduct.getPriceTick())
                .volumeMultiple(pProduct.getVolumeMultiple())
                .underlyingMultiple(pProduct.getUnderlyingMultiple())
                .currency(Currency.CNY.name())
                .maxMarketOrderVolume(pProduct.getMaxMarketOrderVolume())
                .minMarketOrderVolume(pProduct.getMinMarketOrderVolume())
                .maxLimitOrderVolume(pProduct.getMaxLimitOrderVolume())
                .minLimitOrderVolume(pProduct.getMinLimitOrderVolume());
            CtpFuturesProduct.of(productId).ifPresent(p ->
                product.dayTimeStart(p.dayTime.start).dayTimeEnd(p.dayTime.end)
                    .nightTimeStart(p.nightTime.start).nightTimeEnd(p.nightTime.end)
            );
            ProductManager.add(product.build());
            dataLoaded.incrementAndGet();
            if (bIsLast) {
                int loaded = dataLoaded.getAndSet(0);
                log.info("{} 产品信息获取完成！共计{}条", logInfo, loaded);
                // 查询所有合约
                CThostFtdcQryInstrumentField cThostFtdcQryInstrumentField = new CThostFtdcQryInstrumentField();
                int nReqId = reqId.incrementAndGet();
                int ret = cThostFtdcTraderApi.ReqQryInstrument(cThostFtdcQryInstrumentField, nReqId);
                log.info("{} 开始查询合约信息 {} 状态 {}", logInfo, nReqId, ret);
            }
        } catch (Throwable t) {
            log.error("{} {} 处理产品查询回报异常", logInfo, nRequestID, t);
        }
    }

    @Override
    public void OnRspQryInstrument(CThostFtdcInstrumentField pInstrument, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            String productId = pInstrument.getProductID();
            String name = pInstrument.getInstrumentName();
            String symbol = pInstrument.getInstrumentID();
            Exchange exchange = Exchange.of(pInstrument.getExchangeID());
            ProductClass productClass = CtpConstant.productTypeMap.getOrDefault(pInstrument.getProductClass(), ProductClass.UNKNOWN);
            OptionsType optionsType = CtpConstant.optionsTypeMap.getOrDefault(pInstrument.getOptionsType(), OptionsType.UNKNOWN);
            CombinationType combinationType = CtpConstant.combinationTypeMap.getOrDefault(pInstrument.getCombinationType(), CombinationType.Unknown);
            InstLifePhase instLifePhase = CtpConstant.instLifePhaseMap.getOrDefault(pInstrument.getInstLifePhase(), InstLifePhase.NotStart);
            LocalDate openDate = LocalDate.MIN, expireDate = LocalDate.MAX;
            if (Objects.nonNull(pInstrument.getOpenDate())) {
                openDate = LocalDate.parse(pInstrument.getOpenDate(), D_FORMAT_INT_FORMATTER);
            }
            if (Objects.nonNull(pInstrument.getExpireDate())) {
                expireDate = LocalDate.parse(pInstrument.getExpireDate(), D_FORMAT_INT_FORMATTER);
            }
            if (log.isDebugEnabled()) {
                log.debug("{} 合约查询回报 {}-{}-{}-{}-{} {}-{}-{} {}-{}", logInfo, productId, name, symbol,
                    exchange, productClass, optionsType, combinationType, instLifePhase, openDate, expireDate);
            }
            Contract.ContractBuilder builder = Contract.builder()
                .name(name)
                .quoteSymbol(symbol)
                .tradingSymbol(symbol)
                .productId(productId)
                .productClass(productClass)
                .exchange(exchange)
                .currency(Currency.CNY.name())
                .type(ContractType.GATEWAY)
                .trading(pInstrument.getIsTrading() == 1)
                .priceTick(pInstrument.getPriceTick())
                .volumeMultiple(Math.max(1, pInstrument.getVolumeMultiple()))
                .underlyingMultiple(pInstrument.getUnderlyingMultiple())
                .underlyingSymbol(pInstrument.getUnderlyingInstrID())
                .strikePrice(pInstrument.getStrikePrice())
                .optionsType(optionsType)
                .openDate(openDate)
                .lastTradeDate(expireDate)
                .maxMarketOrderVolume(pInstrument.getMaxMarketOrderVolume())
                .minMarketOrderVolume(pInstrument.getMinMarketOrderVolume())
                .maxLimitOrderVolume(pInstrument.getMaxLimitOrderVolume())
                .minLimitOrderVolume(pInstrument.getMinLimitOrderVolume())
                .longMarginRatio(pInstrument.getLongMarginRatio())
                .shortMarginRatio(pInstrument.getShortMarginRatio())
                .gatewayChannel(gateway.channel())
                .gatewayId(gatewayId);
            ProductManager.getOptional(productId, gateway.channel()).ifPresent(p -> {
                builder.productName(p.productName());
                builder.openRatioByMoney(p.openRatioByMoney())
                    .openRatioByVolume(p.openRatioByVolume())
                    .closeRatioByMoney(p.closeRatioByMoney())
                    .closeRatioByVolume(p.closeRatioByVolume())
                    .closeTodayRatioByMoney(p.closeTodayRatioByMoney())
                    .closeTodayRatioByVolume(p.closeTodayRatioByVolume());
            });
            Contract contract = builder.build();
            contractMap.put(symbol, contract);
            IContract ic = ContractManager.add(contract);
            ContractManager.addContractComposite(ic);
            if (ProductClass.FUTURES == productClass) {
                commissionQueue.add(symbol);
            }
            int loaded = dataLoaded.incrementAndGet();
            if (loaded % 1000 == 0) {
                log.info("{} 合约信息获取中... 第{}条", logInfo, loaded);
            }
            if (bIsLast) {
                log.info("{} {} 合约信息获取完成, 共计 {} 条", logInfo, nRequestID, dataLoaded.get());
                instrumentQueried.set(true);
                startIntervalQuery();
            }
        } catch (Throwable t) {
            log.error("{} {} 处理合约查询回报异常", logInfo, nRequestID, t);
        }
    }

    public void queryCommission(String symbol) {
        try {
            if (Objects.isNull(symbol)) {
                return;
            }
            CThostFtdcQryInstrumentCommissionRateField commissionRateField = new CThostFtdcQryInstrumentCommissionRateField();
            commissionRateField.setBrokerID(settings.getBrokerId());
            commissionRateField.setInvestorID(settings.getUserId());
            commissionRateField.setInstrumentID(symbol);
            int nReqId = reqId.incrementAndGet();
            int ret = cThostFtdcTraderApi.ReqQryInstrumentCommissionRate(commissionRateField, nReqId);
            log.debug("{} 开始查询 {} 手续费 {} 状态 {}", logInfo, symbol, nReqId, ret);
            if (ret != 0) {
                commissionQueue.add(symbol);
            }
        } catch (Throwable t) {
            log.error("{} 查询手续费异常", logInfo, t);
        }
    }

    @Override
    public void OnRspQryInstrumentCommissionRate(CThostFtdcInstrumentCommissionRateField pInstrumentCommissionRate, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            if (pInstrumentCommissionRate == null) {
                return;
            }
            String symbol = pInstrumentCommissionRate.getInstrumentID();
            double openRatioByMoney = pInstrumentCommissionRate.getOpenRatioByMoney();
            double openRatioByVolume = pInstrumentCommissionRate.getOpenRatioByVolume();
            double closeRatioByMoney = pInstrumentCommissionRate.getCloseRatioByMoney();
            double closeRatioByVolume = pInstrumentCommissionRate.getCloseRatioByVolume();
            double closeTodayRatioByMoney = pInstrumentCommissionRate.getCloseTodayRatioByMoney();
            double closeTodayRatioByVolume = pInstrumentCommissionRate.getCloseTodayRatioByVolume();
            ProductManager.getOptional(symbol, gateway.channel()).ifPresent(p ->
                ProductManager.add(
                    p.toBuilder().openRatioByMoney(openRatioByMoney)
                        .openRatioByVolume(openRatioByVolume)
                        .closeRatioByMoney(closeRatioByMoney)
                        .closeRatioByVolume(closeRatioByVolume)
                        .closeTodayRatioByMoney(closeTodayRatioByMoney)
                        .closeTodayRatioByVolume(closeTodayRatioByVolume)
                        .build()
                ));
        } catch (Throwable t) {
            log.error("{} {} 处理查询手续费回报异常", logInfo, nRequestID, t);
        }
    }

    private void stopQuery() {
        if (Objects.nonNull(accountTimer)) {
            accountTimer.cancel();
            accountTimer = null;
        }
        if (Objects.nonNull(positionTimer)) {
            positionTimer.cancel();
            positionTimer = null;
        }
        if (Objects.nonNull(commissionTimer)) {
            commissionTimer.cancel();
            commissionTimer = null;
        }
    }

    private void startIntervalQuery() {
        if (accountTimer != null || positionTimer != null || commissionTimer != null) {
            log.error("{} 定时查询账户和持仓及手续费线程已存在, 首先终止", logInfo);
            stopQuery();
        }
        accountTimer = new Timer("ctp-account-query", true);
        accountTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (cThostFtdcTraderApi == null) {
                    log.error("{} API实例不存在, 退出定时查询账户", logInfo);
                    return;
                }
                if (!loginStatus) {
                    log.warn("{} 尚未登陆, 跳过定时查询账户", logInfo);
                    return;
                }
                queryAccount();
            }

        }, 0L, 3000L);
        positionTimer = new Timer("ctp-position-query", true);
        positionTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (cThostFtdcTraderApi == null) {
                    log.error("{} API实例不存在, 退出定时查询持仓", logInfo);
                    return;
                }
                if (!loginStatus) {
                    log.warn("{} 尚未登陆, 跳过查询持仓", logInfo);
                    return;
                }
                queryPosition();
            }
        }, 1250L, 1250L);
        commissionTimer = new Timer("ctp-commission-query", true);
        commissionTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (cThostFtdcTraderApi == null) {
                    log.error("{} API实例不存在, 退出定时查询持仓", logInfo);
                    return;
                }
                if (!loginStatus) {
                    log.warn("{} 尚未登陆, 跳过查询持仓", logInfo);
                    return;
                }
                String symbol = commissionQueue.poll();
                if (Objects.nonNull(symbol)) {
                    queryCommission(symbol);
                } else {
                    log.warn("{} 合约手续费查询结束, 清理定时任务", logInfo);
                    commissionTimer.cancel();
                }
            }
        }, 0, 500L);
    }

    public void queryAccount() {
        if (cThostFtdcTraderApi == null) {
            log.warn("{} 尚未初始化, 无法查询账户", logInfo);
            return;
        }
        if (!loginStatus) {
            log.warn("{} 尚未登录, 无法查询账户", logInfo);
            return;
        }
        if (!investorNameQueried.get()) {
            log.warn("{} 尚未获取到投资者姓名, 无法查询账户", logInfo);
            return;
        }
        if (!instrumentQueried.get()) {
            log.warn("{} 尚未获取到合约信息,无法查询账户", logInfo);
            return;
        }
        try {
            CThostFtdcQryTradingAccountField cThostFtdcQryTradingAccountField = new CThostFtdcQryTradingAccountField();
            int nReqId = reqId.incrementAndGet();
            int ret = cThostFtdcTraderApi.ReqQryTradingAccount(cThostFtdcQryTradingAccountField, nReqId);
            log.debug("{} 开始查询账户 {} 状态 {}", logInfo, nReqId, ret);
        } catch (Throwable t) {
            log.error("{} 查询账户异常", logInfo, t);
        }
    }

    @Override
    public void OnRspQryTradingAccount(CThostFtdcTradingAccountField pTradingAccount, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            Account account = Account.builder()
                .updateTimestamp(System.currentTimeMillis())
                .gatewayId(gatewayId)
                .accountId(pTradingAccount.getAccountID())
                .currency(Currency.CNY.name())
                .balance(pTradingAccount.getBalance())
                .available(pTradingAccount.getAvailable())
                .currMargin(pTradingAccount.getCurrMargin())
                .commission(pTradingAccount.getCommission())
                .closeProfit(pTradingAccount.getCloseProfit())
                .positionProfit(pTradingAccount.getPositionProfit())
                .deposit(pTradingAccount.getDeposit())
                .withdraw(pTradingAccount.getWithdraw())
                .frozenMargin(pTradingAccount.getFrozenMargin())
                .frozenCash(pTradingAccount.getFrozenCash())
                .frozenCommission(pTradingAccount.getFrozenCommission())
                .preDeposit(pTradingAccount.getPreDeposit())
                .preBalance(pTradingAccount.getPreBalance())
                .preMargin(pTradingAccount.getPreMargin())
                .build();
            log.debug("{} {} 账户信息 {}", logInfo, nRequestID, account);
        } catch (Throwable t) {
            log.error("{} {} 处理查询账户回报异常", logInfo, nRequestID, t);
            gateway.disconnect();
        }
    }

    public void queryPosition() {
        if (cThostFtdcTraderApi == null) {
            log.warn("{} 尚未初始化, 无法查询持仓", logInfo);
            return;
        }
        if (!loginStatus) {
            log.warn("{} 尚未登录, 无法查询持仓", logInfo);
            return;
        }
        if (!investorNameQueried.get()) {
            log.warn("{} 尚未获取到投资者姓名, 无法查询持仓", logInfo);
            return;
        }
        if (!instrumentQueried.get()) {
            log.warn("{} 尚未获取到合约信息, 无法查询持仓", logInfo);
            return;
        }
        try {
            CThostFtdcQryInvestorPositionField cThostFtdcQryInvestorPositionField = new CThostFtdcQryInvestorPositionField();
            cThostFtdcQryInvestorPositionField.setBrokerID(settings.getBrokerId());
            cThostFtdcQryInvestorPositionField.setInvestorID(settings.getUserId());
            int nReqId = reqId.incrementAndGet();
            int ret = cThostFtdcTraderApi.ReqQryInvestorPosition(cThostFtdcQryInvestorPositionField, nReqId);
            log.debug("{} 开始查询持仓 {} 状态 {}", logInfo, nReqId, ret);
        } catch (Throwable t) {
            log.error("{} 查询持仓异常", logInfo, t);
        }
    }

    private Position calcuPosition(Contract contract, PositionDirection direction, List<Position> list) {
        double tdPosition = 0;
        double tdFrozen = 0;
        double ydPosition = 0;
        double ydFrozen = 0;
        double openCost = 0;
        double positionCost = 0;
        double settlementPrice = 0;
        double positionProfit = 0;
        double useMargin = 0;
        double exchangeMargin = 0;
        for (Position p : list) {
            tdPosition += p.tdPosition();
            tdFrozen += p.tdFrozen();
            ydPosition += p.ydPosition();
            ydFrozen += p.ydFrozen();
            openCost += p.openCost();
            positionCost += p.positionCost();
            settlementPrice += p.settlementPrice();
            positionProfit += p.positionProfit();
            useMargin += p.useMargin();
            exchangeMargin += p.exchangeMargin();
        }
        int factor = switch (direction) {
            case PD_Long -> 1;
            case PD_Short -> -1;
            default -> throw new IllegalArgumentException(contract.unifiedSymbol() + " 未定义方向: " + direction);
        };
        double pos = tdPosition + ydPosition;
        double openPrice = pos == 0 ? 0 : openCost / (pos * contract.volumeMultiple());
        double openPriceDiff = factor * (settlementPrice - openPrice);
        return list.getFirst().toBuilder()
            .positionDirection(direction)
            .position(pos)
            .frozen(tdFrozen + ydFrozen)
            .ydPosition(ydPosition)
            .ydFrozen(ydFrozen)
            .tdPosition(tdPosition)
            .tdFrozen(tdFrozen)
            .openCost(openCost)
            .positionCost(positionCost)
            .settlementPrice(settlementPrice)
            .positionProfit(positionProfit)
            .positionProfitRatio(useMargin == 0 ? 0 : positionProfit / useMargin)
            .useMargin(useMargin)
            .exchangeMargin(exchangeMargin)
            .openPrice(openPrice)
            .openPriceDiff(openPriceDiff)
            .build();
    }

    @Override
    public void OnRspQryInvestorPosition(CThostFtdcInvestorPositionField pInvestorPosition, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        try {
            if (pInvestorPosition == null || Objects.isNull(pInvestorPosition.getInstrumentID())) {
                return;
            }
            String symbol = pInvestorPosition.getInstrumentID();
            if (!instrumentQueried.get()) {
                log.debug("{} 尚未获取到合约信息, 暂时不处理持仓数据, 合约: {}", logInfo, symbol);
                return;
            }
            Contract contract = contractMap.get(symbol);
            PositionDirection direction = CtpConstant.positionDirectionMap.getOrDefault(pInvestorPosition.getPosiDirection(), PositionDirection.PD_Unknown);
            int pos = pInvestorPosition.getPosition(), tdPos = 0, ydPos = 0, tdFrozen = 0, ydFrozen = 0;
            if ('1' == pInvestorPosition.getPositionDate()) {
                tdPos = pos;
                tdFrozen = pInvestorPosition.getLongFrozen() + pInvestorPosition.getShortFrozen();
            } else {
                ydPos = pos;
                ydFrozen = pInvestorPosition.getLongFrozen() + pInvestorPosition.getShortFrozen();
            }
            double positionProfit = pInvestorPosition.getPositionProfit();
            double useMargin = pInvestorPosition.getUseMargin();
            Position position = Position.builder()
                .updateTimestamp(System.currentTimeMillis())
                .gatewayChannel(gateway.channel())
                .gatewayId(gatewayId)
                .quoteSymbol(symbol)
                .tradingSymbol(symbol)
                .exchange(contract.exchange())
                .productClass(contract.productClass())
                .currency(contract.currency())
                .positionDirection(direction)
                .position(pos)
                .frozen(tdFrozen + ydFrozen)
                .ydPosition(ydPos)
                .ydFrozen(ydFrozen)
                .tdPosition(tdPos)
                .tdFrozen(tdFrozen)
                .openCost(pInvestorPosition.getOpenCost())
                .positionCost(pInvestorPosition.getPositionCost())
                .settlementPrice(pInvestorPosition.getSettlementPrice())
                .positionProfit(positionProfit)
                .positionProfitRatio(useMargin == 0 ? 0 : positionProfit / useMargin)
                .useMargin(useMargin)
                .exchangeMargin(pInvestorPosition.getExchangeMargin())
                .build();
            switch (direction) {
                case PD_Long:
                    synchronized (positionLongCacheMap) {
                        List<Position> list = positionLongCacheMap.get(contract);
                        if (Objects.isNull(list)) {
                            list = new ArrayList<>();
                            positionLongCacheMap.put(contract, list);
                        }
                        list.add(position);
                    }
                    break;
                case PD_Short:
                    synchronized (positionShortCacheMap) {
                        List<Position> list = positionShortCacheMap.get(contract);
                        if (Objects.isNull(list)) {
                            list = new ArrayList<>();
                            positionShortCacheMap.put(contract, list);
                        }
                        list.add(position);
                    }
                    break;
                default:
                    log.error("{} {} 未定义持仓方向", logInfo, nRequestID);
            }
            if (bIsLast) {
                Map.Entry<Contract, List<Position>> next;
                for (Iterator<Map.Entry<Contract, List<Position>>> it = positionLongCacheMap.entrySet().iterator(); it.hasNext(); ) {
                    next = it.next();
                    Position calcuPosition = calcuPosition(next.getKey(), PositionDirection.PD_Long, next.getValue());
                    log.debug("{} {} 多头持仓 {}", logInfo, nRequestID, calcuPosition);
                    it.remove();
                }
                for (Iterator<Map.Entry<Contract, List<Position>>> it = positionShortCacheMap.entrySet().iterator(); it.hasNext(); ) {
                    next = it.next();
                    Position calcuPosition = calcuPosition(next.getKey(), PositionDirection.PD_Short, next.getValue());
                    log.debug("{} {} 空头持仓 {}", logInfo, nRequestID, calcuPosition);
                    it.remove();
                }
            }
        } catch (Throwable t) {
            log.error("{} {} 处理查询持仓回报异常", logInfo, nRequestID, t);
            gateway.disconnect();
        }
    }

    private void onOrder(CThostFtdcOrderField pOrder) {
        long sysTimestamp = System.currentTimeMillis();
        gateway.orderRef.incrementAndGet();
        try {
            String symbol = pOrder.getInstrumentID();
            String orderRef = pOrder.getOrderRef().trim();
            String orderSysId = pOrder.getOrderSysID();

            Exchange exchange = Exchange.of(pOrder.getExchangeID());
            Direction direction = CtpConstant.directionMap.getOrDefault(pOrder.getDirection(), Direction.D_Unknown);
            OffsetFlag offsetFlag = CtpConstant.offsetFlagMap.getOrDefault(pOrder.getCombOffsetFlag().toCharArray()[0], OffsetFlag.OF_Unknown);
            OrderStatus orderStatus = CtpConstant.orderStatusMap.get(pOrder.getOrderStatus());
            OrderPriceType orderPriceType = CtpConstant.orderPriceTypeMap.getOrDefault(pOrder.getOrderPriceType(), OrderPriceType.OPT_Unknown);
            HedgeFlag hedgeFlag = CtpConstant.hedgeFlagMap.getOrDefault(pOrder.getCombHedgeFlag(), HedgeFlag.HF_Unknown);
            VolumeCondition volumeCondition = CtpConstant.volumeConditionMap.getOrDefault(pOrder.getVolumeCondition(), VolumeCondition.VC_Unknown);
            ContingentCondition contingentCondition = CtpConstant.contingentConditionMap.getOrDefault(pOrder.getContingentCondition(), ContingentCondition.CC_Unknown);
            TimeCondition timeCondition = CtpConstant.timeConditionMap.getOrDefault(pOrder.getTimeCondition(), TimeCondition.TC_Unknown);
            ForceCloseReason forceCloseReason = CtpConstant.forceCloseReasonMap.getOrDefault(pOrder.getForceCloseReason(), ForceCloseReason.FCR_Unknown);

            LocalDate nowDay = LocalDate.now(), tradingDay, orderDate;
            if (StringUtils.isBlank(pOrder.getTradingDay()) || Integer.parseInt(pOrder.getTradingDay()) == 0) {
                tradingDay = this.tradingDay;
            } else {
                tradingDay = LocalDate.parse(pOrder.getTradingDay(), D_FORMAT_INT_FORMATTER);
            }
            if (StringUtils.isBlank(pOrder.getInsertDate()) || Integer.parseInt(pOrder.getInsertDate()) == 0) {
                orderDate = nowDay;
            } else {
                orderDate = LocalDate.parse(pOrder.getInsertDate(), D_FORMAT_INT_FORMATTER);
            }
            LocalTime nowTime = LocalTime.now(), orderTime, cancelTime = null;
            if (StringUtils.isBlank(pOrder.getInsertTime())) {
                orderTime = nowTime;
            } else {
                orderTime = LocalTime.parse(pOrder.getInsertTime(), T_FORMAT_FORMATTER);
            }
            if (StringUtils.isNotBlank(pOrder.getCancelTime())) {
                cancelTime = LocalTime.parse(pOrder.getCancelTime(), T_FORMAT_FORMATTER);
            }
            Order order = Order.builder().gatewayId(gatewayId)
                .userId(pOrder.getUserID())
                .orderRef(orderRef)
                .orderSysId(orderSysId)
                .quoteSymbol(symbol)
                .tradingSymbol(symbol)
                .exchange(exchange)
                .orderPriceType(orderPriceType)
                .direction(direction)
                .offsetFlag(offsetFlag)
                .hedgeFlag(hedgeFlag)
                .volumeCondition(volumeCondition)
                .contingentCondition(contingentCondition)
                .timeCondition(timeCondition)
                .forceCloseReason(forceCloseReason)
                .gtdDate(pOrder.getGTDDate())
                .price(pOrder.getLimitPrice())
                .volume(pOrder.getVolumeTotalOriginal())
                .minVolume(pOrder.getMinVolume())
                .tradedVolume(pOrder.getVolumeTraded())
                .volumeTotal(pOrder.getVolumeTotal())
                .stopPrice(pOrder.getStopPrice())
                .tradingDay(tradingDay)
                .orderDate(orderDate)
                .orderTime(orderTime)
                .cancelTime(cancelTime)
                .updateSystemTimestamp(sysTimestamp)
                .orderStatus(orderStatus)
                .orderStatusMsg(pOrder.getStatusMsg())
                .build();
            log.info("{} 委托回报 {}", logInfo, order);
        } catch (Throwable t) {
            log.error("{} 订单回报解析异常", logInfo, t);
        }
    }

    @Override
    public void OnRtnOrder(CThostFtdcOrderField pOrder) {
        onOrder(pOrder);
    }

    private void onTrade(CThostFtdcTradeField pTrade) {
        long systemTimestamp = System.currentTimeMillis();
        try {
            String symbol = pTrade.getInstrumentID();
            String orderRef = pTrade.getOrderRef().trim();
            String orderSysId = pTrade.getOrderSysID();
            String tradeId = pTrade.getTradeID();

            Exchange exchange = Exchange.of(pTrade.getExchangeID());
            Direction direction = CtpConstant.directionMap.getOrDefault(pTrade.getDirection(), Direction.D_Unknown);
            OffsetFlag offsetFlag = CtpConstant.offsetFlagMap.getOrDefault(pTrade.getOffsetFlag(), OffsetFlag.OF_Unknown);
            HedgeFlag hedgeFlag = CtpConstant.hedgeFlagMap.getOrDefault(String.valueOf(pTrade.getHedgeFlag()), HedgeFlag.HF_Unknown);
            TradeType tradeType = CtpConstant.tradeTypeMap.getOrDefault(pTrade.getTradeType(), TradeType.TT_Unknown);
            PriceSource priceSource = CtpConstant.priceSourceMap.getOrDefault(pTrade.getTradeType(), PriceSource.PSRC_Unknown);

            LocalDate nowDay = LocalDate.now(), tradingDay, tradeDate;
            if (StringUtils.isBlank(pTrade.getTradingDay()) || Integer.parseInt(pTrade.getTradingDay()) == 0) {
                tradingDay = this.tradingDay;
            } else {
                tradingDay = LocalDate.parse(pTrade.getTradingDay(), D_FORMAT_INT_FORMATTER);
            }
            if (StringUtils.isBlank(pTrade.getTradeDate()) || Integer.parseInt(pTrade.getTradeDate()) == 0) {
                tradeDate = nowDay;
            } else {
                tradeDate = LocalDate.parse(pTrade.getTradeDate(), D_FORMAT_INT_FORMATTER);
            }
            LocalTime nowTime = LocalTime.now(), tradeTime;
            if (StringUtils.isBlank(pTrade.getTradeTime())) {
                tradeTime = nowTime;
            } else {
                tradeTime = LocalTime.parse(pTrade.getTradeTime(), T_FORMAT_FORMATTER);
            }
            Trade trade = Trade.builder().gatewayId(gatewayId)
                .userId(pTrade.getUserID())
                .orderRef(orderRef)
                .orderSysId(orderSysId)
                .tradeId(tradeId)
                .quoteSymbol(symbol)
                .tradingSymbol(symbol)
                .exchange(exchange)
                .direction(direction)
                .offsetFlag(offsetFlag)
                .hedgeFlag(hedgeFlag)
                .price(pTrade.getPrice())
                .volume(pTrade.getVolume())
                .tradingDay(tradingDay)
                .tradeDate(tradeDate)
                .tradeTime(tradeTime)
                .tradeTimestamp(LocalDateTime.of(tradeDate, tradeTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli())
                .tradeSystemTimestamp(systemTimestamp)
                .tradeType(tradeType)
                .priceSource(priceSource)
                .build();
            log.info("{} 成交回报 {}", logInfo, trade);
            // TODO 发送成交
        } catch (Throwable t) {
            log.error("{} 成交回报解析异常", logInfo, t);
        }
    }

    @Override
    public void OnRtnTrade(CThostFtdcTradeField pTrade) {
        onTrade(pTrade);
    }

    public Order submitOrder(Order order) {
        long systemTimestamp = System.currentTimeMillis();
        if (cThostFtdcTraderApi == null) {
            log.warn("{} {} 交易接口尚未初始化,无法发单", order.orderId(), logInfo);
            return order.toBuilder().submitSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Local_UnSubmit).orderStatusMsg("交易接口尚未初始化").build();
        }
        if (!loginStatus) {
            log.warn("{} {} 交易接口尚未登录,无法发单", order.orderId(), logInfo);
            return order.toBuilder().submitSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Local_UnSubmit).orderStatusMsg("交易接口尚未登录").build();
        }
        String orderRefStr = tradingDay.format(YMD_FORMAT_INT_FORMATTER) + gateway.orderRef.incrementAndGet();
        CThostFtdcInputOrderField cThostFtdcInputOrderField = new CThostFtdcInputOrderField();
        cThostFtdcInputOrderField.setOrderRef(orderRefStr);
        cThostFtdcInputOrderField.setInvestorID(settings.getUserId());
        cThostFtdcInputOrderField.setUserID(settings.getUserId());
        cThostFtdcInputOrderField.setBrokerID(settings.getBrokerId());
        cThostFtdcInputOrderField.setInstrumentID(order.tradingSymbol());
        cThostFtdcInputOrderField.setExchangeID(order.exchange().name());
        cThostFtdcInputOrderField.setLimitPrice(order.price());
        cThostFtdcInputOrderField.setVolumeTotalOriginal((int) order.volume());
        cThostFtdcInputOrderField.setOrderPriceType(CtpConstant.orderPriceTypeMapReverse.getOrDefault(order.orderPriceType(), '\0'));
        cThostFtdcInputOrderField.setDirection(CtpConstant.directionMapReverse.getOrDefault(order.direction(), '\0'));
        cThostFtdcInputOrderField.setCombOffsetFlag(String.valueOf(CtpConstant.offsetFlagMapReverse.getOrDefault(order.offsetFlag(), '\0')));
        cThostFtdcInputOrderField.setCombHedgeFlag(CtpConstant.hedgeFlagMapReverse.get(HedgeFlag.HF_Speculation));
        cThostFtdcInputOrderField.setContingentCondition(CtpConstant.contingentConditionMapReverse.get(order.contingentCondition()));
        cThostFtdcInputOrderField.setTimeCondition(CtpConstant.timeConditionMapReverse.getOrDefault(order.timeCondition(), '\0'));
        cThostFtdcInputOrderField.setVolumeCondition(CtpConstant.volumeConditionMapReverse.getOrDefault(order.volumeCondition(), '\0'));
        cThostFtdcInputOrderField.setForceCloseReason(CtpConstant.forceCloseReasonMapReverse.get(ForceCloseReason.FCR_NotForceClose));
        cThostFtdcInputOrderField.setIsAutoSuspend(0);
        cThostFtdcInputOrderField.setIsSwapOrder(0);
        cThostFtdcInputOrderField.setMinVolume((int) order.minVolume());
        cThostFtdcInputOrderField.setStopPrice(order.stopPrice());
        int nReqId = reqId.incrementAndGet();
        int ret = cThostFtdcTraderApi.ReqOrderInsert(cThostFtdcInputOrderField, nReqId);
        log.info("{} 开始报单 {} 状态 {}", logInfo, nReqId, ret);
        if (ret == 0) {
            return order.toBuilder().gatewayId(gatewayId).userId(settings.getUserId())
                .orderRef(orderRefStr).submitSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Local_Submitted).build();
        }
        return order.toBuilder().gatewayId(gatewayId).userId(settings.getUserId())
            .orderRef(orderRefStr).submitSystemTimestamp(systemTimestamp)
            .orderStatus(OrderStatus.OS_Local_UnSubmit).orderStatusMsg("交易API调用失败").build();
    }

    @Override
    public void OnErrRtnOrderInsert(CThostFtdcInputOrderField pInputOrder, CThostFtdcRspInfoField pRspInfo) {
        long systemTimestamp = System.currentTimeMillis();
        String symbol = pInputOrder.getInstrumentID();
        String orderRefStr = StringUtils.trim(pInputOrder.getOrderRef());
        log.error("{} OnErrRtnOrderInsert错误 {} {} 错误ID:{},错误信息:{}", logInfo, symbol, orderRefStr,
            pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
        Direction direction = CtpConstant.directionMap.getOrDefault(pInputOrder.getDirection(), Direction.D_Unknown);
        OffsetFlag offsetFlag = CtpConstant.offsetFlagMap.getOrDefault(pInputOrder.getCombOffsetFlag().toCharArray()[0], OffsetFlag.OF_Unknown);
        OrderPriceType orderPriceType = CtpConstant.orderPriceTypeMap.getOrDefault(pInputOrder.getOrderPriceType(), OrderPriceType.OPT_Unknown);
        HedgeFlag hedgeFlag = CtpConstant.hedgeFlagMap.getOrDefault(pInputOrder.getCombHedgeFlag(), HedgeFlag.HF_Unknown);
        VolumeCondition volumeCondition = CtpConstant.volumeConditionMap.getOrDefault(pInputOrder.getVolumeCondition(), VolumeCondition.VC_Unknown);
        ContingentCondition contingentCondition = CtpConstant.contingentConditionMap.getOrDefault(pInputOrder.getContingentCondition(), ContingentCondition.CC_Unknown);
        TimeCondition timeCondition = CtpConstant.timeConditionMap.getOrDefault(pInputOrder.getTimeCondition(), TimeCondition.TC_Unknown);
        ForceCloseReason forceCloseReason = CtpConstant.forceCloseReasonMap.getOrDefault(pInputOrder.getForceCloseReason(), ForceCloseReason.FCR_Unknown);
        Order order = Order.builder().gatewayId(gatewayId)
            .userId(pInputOrder.getUserID())
            .orderRef(orderRefStr)
            .quoteSymbol(symbol)
            .tradingSymbol(symbol)
            .exchange(Exchange.of(pInputOrder.getExchangeID()))
            .orderPriceType(orderPriceType)
            .direction(direction)
            .offsetFlag(offsetFlag)
            .hedgeFlag(hedgeFlag)
            .volumeCondition(volumeCondition)
            .contingentCondition(contingentCondition)
            .timeCondition(timeCondition)
            .forceCloseReason(forceCloseReason)
            .gtdDate(pInputOrder.getGTDDate())
            .price(pInputOrder.getLimitPrice())
            .volume(pInputOrder.getVolumeTotalOriginal())
            .minVolume(pInputOrder.getMinVolume())
            .stopPrice(pInputOrder.getStopPrice())
            .tradingDay(tradingDay)
            .updateSystemTimestamp(systemTimestamp)
            .orderStatus(OrderStatus.OS_Rejected)
            .orderStatusMsg(pRspInfo.getErrorMsg())
            .build();
        log.error("{} OnErrRtnOrderInsert错误 {}", logInfo, order);
        // TODO 发送错误日志
    }

    public Order cancelOrder(Order order) {
        long systemTimestamp = System.currentTimeMillis();
        if (cThostFtdcTraderApi == null) {
            log.warn("{} 交易接口尚未初始化,无法撤单", logInfo);
            return order.toBuilder().updateSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Local_UnCancel).orderStatusMsg("交易接口尚未初始化").build();
        }
        if (!loginStatus) {
            log.warn("{} 交易接口尚未登录,无法撤单", logInfo);
            return order.toBuilder().updateSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Local_UnCancel).orderStatusMsg("交易接口尚未登录").build();
        }
        CThostFtdcInputOrderActionField cThostFtdcInputOrderActionField = new CThostFtdcInputOrderActionField();
        if (StringUtils.isNotEmpty(order.orderSysId())) {
            cThostFtdcInputOrderActionField.setOrderSysID(order.orderSysId());
        }
        cThostFtdcInputOrderActionField.setOrderRef(order.orderRef());
        cThostFtdcInputOrderActionField.setInstrumentID(order.tradingSymbol());
        cThostFtdcInputOrderActionField.setExchangeID(order.exchange().toString());
        cThostFtdcInputOrderActionField.setFrontID(frontId);
        cThostFtdcInputOrderActionField.setSessionID(sessionId);
        cThostFtdcInputOrderActionField.setActionFlag(jctpv6v3v15x64apiConstants.THOST_FTDC_AF_Delete);
        cThostFtdcInputOrderActionField.setBrokerID(settings.getBrokerId());
        cThostFtdcInputOrderActionField.setInvestorID(settings.getUserId());
        cThostFtdcInputOrderActionField.setUserID(settings.getUserId());
        int nReqId = reqId.incrementAndGet();
        int ret = cThostFtdcTraderApi.ReqOrderAction(cThostFtdcInputOrderActionField, nReqId);
        log.info("{} 开始撤单 {} 状态 {}", logInfo, nReqId, ret);
        if (ret == 0) {
            return order.toBuilder().gatewayId(gatewayId).updateSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Local_Canceled).build();
        }
        return order.toBuilder().gatewayId(gatewayId).updateSystemTimestamp(systemTimestamp)
            .orderStatus(OrderStatus.OS_Local_UnCancel).orderStatusMsg("交易API调用失败").build();
    }

    @Override
    public void OnRspOrderAction(CThostFtdcInputOrderActionField pInputOrderAction, CThostFtdcRspInfoField pRspInfo, int nRequestID, boolean bIsLast) {
        long systemTimestamp = System.currentTimeMillis();
        if (pRspInfo != null) {
            String symbol = pInputOrderAction.getInstrumentID();
            String orderRefStr = StringUtils.trim(pInputOrderAction.getOrderRef());
            log.error("{} OnRspOrderAction错误 {} {} 错误ID:{},错误信息:{}", logInfo, symbol, orderRefStr,
                pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
            Order order = Order.builder().gatewayId(gatewayId)
                .userId(pInputOrderAction.getUserID())
                .orderRef(orderRefStr)
                .orderSysId(pInputOrderAction.getOrderSysID())
                .quoteSymbol(symbol)
                .tradingSymbol(symbol)
                .exchange(Exchange.of(pInputOrderAction.getExchangeID()))
                .tradingDay(tradingDay)
                .updateSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Rejected)
                .orderStatusMsg(pRspInfo.getErrorMsg())
                .build();
            log.error("{} OnRspOrderAction错误 {}", logInfo, order);
            // TODO 发送错误日志
        } else {
            log.error("{} OnRspOrderAction错误,无有效信息", logInfo);
        }
    }

    @Override
    public void OnErrRtnOrderAction(CThostFtdcOrderActionField pOrderAction, CThostFtdcRspInfoField pRspInfo) {
        long systemTimestamp = System.currentTimeMillis();
        if (pRspInfo != null) {
            String symbol = pOrderAction.getInstrumentID();
            String orderRefStr = StringUtils.trim(pOrderAction.getOrderRef());
            log.error("{} OnErrRtnOrderAction错误 {} {} 错误ID:{},错误信息:{}", logInfo, symbol, orderRefStr,
                pRspInfo.getErrorID(), pRspInfo.getErrorMsg());
            Order order = Order.builder().gatewayId(gatewayId)
                .userId(pOrderAction.getUserID())
                .orderRef(orderRefStr)
                .orderSysId(pOrderAction.getOrderSysID())
                .quoteSymbol(symbol)
                .tradingSymbol(symbol)
                .exchange(Exchange.of(pOrderAction.getExchangeID()))
                .tradingDay(tradingDay)
                .updateSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Rejected)
                .orderStatusMsg(pRspInfo.getErrorMsg())
                .build();
            log.error("{} OnErrRtnOrderAction错误 {}", logInfo, order);
            // TODO 发送错误日志
        } else {
            log.error("{} OnErrRtnOrderAction错误,无有效信息", logInfo);
        }
    }
}
