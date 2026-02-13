package com.starquant.gateway.ctp.x64v6v3v15v;

import com.starquant.core.constant.GatewayUsage;
import com.starquant.core.constant.Platform;
import com.starquant.core.model.Gateway;
import com.starquant.core.model.Order;
import com.starquant.core.model.Tick;
import com.starquant.gateway.ctp.CtpGatewayAbstract;
import com.starquant.gateway.ctp.CtpGatewaySettings;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class CtpGatewayAdapter extends CtpGatewayAbstract {

    protected final CtpGatewaySettings settings;
    protected final String logInfo;
    protected CtpMarketSpi marketSpi;
    protected CtpTradeSpi tradeSpi;

    protected final AtomicInteger orderRef = new AtomicInteger(); // 订单编号

    static {
        try {
            switch (Platform.current()) {
                case WINDOWS -> {
                    log.info("开始复制CTP运行库");
                    String tempLibPath = System.getProperty("java.io.tmpdir") + File.separator + "ctp" + File.separator + "lib" + File.separator + "jctpv6v3v15x64api" + File.separator;

                    copyURLToFile(tempLibPath, CtpGatewayAdapter.class.getResource("/assembly/libiconv.dll"));
                    copyURLToFile(tempLibPath, CtpGatewayAdapter.class.getResource("/assembly/jctpv6v3v15x64api/thostmduserapi_se.dll"));
                    copyURLToFile(tempLibPath, CtpGatewayAdapter.class.getResource("/assembly/jctpv6v3v15x64api/thosttraderapi_se.dll"));
                    copyURLToFile(tempLibPath, CtpGatewayAdapter.class.getResource("/assembly/jctpv6v3v15x64api/jctpv6v3v15x64api.dll"));

                    log.info("开始加载CTP运行库");
                    System.load(tempLibPath + File.separator + "libiconv.dll");
                    System.load(tempLibPath + File.separator + "thostmduserapi_se.dll");
                    System.load(tempLibPath + File.separator + "thosttraderapi_se.dll");
                    System.load(tempLibPath + File.separator + "jctpv6v3v15x64api.dll");
                }
                case LINUX -> {
                    log.info("开始复制CTP运行库");
                    String tempLibPath = "/tmp" + File.separator + "jctp" + File.separator + "lib" + File.separator + "jctpv6v3v15x64api" + File.separator;

                    copyURLToFile(tempLibPath, CtpGatewayAdapter.class.getResource("/assembly/jctpv6v3v15x64api/libthostmduserapi_se.so"));
                    copyURLToFile(tempLibPath, CtpGatewayAdapter.class.getResource("/assembly/jctpv6v3v15x64api/libthosttraderapi_se.so"));
                    copyURLToFile(tempLibPath, CtpGatewayAdapter.class.getResource("/assembly/jctpv6v3v15x64api/libjctpv6v3v15x64api.so"));

                    log.info("开始加载CTP运行库");
                    System.load(tempLibPath + File.separator + "libthostmduserapi_se.so");
                    System.load(tempLibPath + File.separator + "libthosttraderapi_se.so");
                    System.load(tempLibPath + File.separator + "libjctpv6v3v15x64api.so");
                }
                default -> throw new IllegalArgumentException("Unexpected value: " + Platform.current());
            }
        } catch (Throwable t) {
            log.error("CTP运行库加载失败", t);
        }
    }

    public CtpGatewayAdapter(Gateway gateway) {
        super(gateway);
        this.settings = (CtpGatewaySettings) gateway.getSettings();
        this.logInfo = usage().label + "网关-[" + gatewayId() + "] [→] ";
        switch (usage()) {
            case MARKET:
                marketSpi = new CtpMarketSpi(this);
                break;
            case TRADE:
                tradeSpi = new CtpTradeSpi(this);
                break;
            default:
                throw new IllegalArgumentException("Unexpected value: " + usage());
        }
    }

    @Override
    public void connect() {
        if (GatewayUsage.MARKET == usage()) {
            if (marketSpi == null) {
                marketSpi = new CtpMarketSpi(this);
            }
            marketSpi.connect();
        } else if (GatewayUsage.TRADE == usage()) {
            if (tradeSpi == null) {
                tradeSpi = new CtpTradeSpi(this);
            }
            tradeSpi.connect();
        }
    }

    @Override
    public void disconnect() {
        final CtpMarketSpi mdSpiForDisconnect = marketSpi;
        final CtpTradeSpi tdSpiForDisconnect = tradeSpi;
        marketSpi = null;
        tradeSpi = null;
        if (mdSpiForDisconnect != null) {
            mdSpiForDisconnect.disconnect();
        }
        if (tdSpiForDisconnect != null) {
            tdSpiForDisconnect.disconnect();
        }
        log.warn("{} 异步断开操作完成", logInfo);
    }

    @Override
    public boolean subscribe(String symbol) {
        if (GatewayUsage.MARKET == usage()) {
            if (marketSpi == null) {
                log.error("{} 行情接口尚未初始化或已断开, {} 合约订阅失败", logInfo, symbol);
                return false;
            }
            return marketSpi.subscribe(symbol);
        }
        log.warn("{} 不包含订阅功能", logInfo);
        return false;
    }

    @Override
    public boolean unsubscribe(String symbol) {
        if (GatewayUsage.MARKET == usage()) {
            if (marketSpi == null) {
                log.error("{} 行情接口尚未初始化或已断开, {} 合约退订失败", logInfo, symbol);
                return false;
            }
            return marketSpi.unsubscribe(symbol);
        }
        log.warn("{} 不包含取消订阅功能", logInfo);
        return false;
    }

    @Override
    public boolean isActive() {
        if (Objects.isNull(marketSpi)) {
            return false;
        }
        return marketSpi.isActive();
    }

    @Override
    public Optional<Tick> lastTick(String symbol) {
        if (Objects.isNull(marketSpi)) {
            return Optional.empty();
        }
        return marketSpi.lastTick(symbol);
    }

    @Override
    public Order submitOrder(Order order) {
        if (isConnected()) {
            return tradeSpi.submitOrder(order);
        }
        throw new IllegalStateException(logInfo + " 未连线");
    }

    @Override
    public Order cancelOrder(Order order) {
        if (isConnected()) {
            return tradeSpi.cancelOrder(order);
        }
        throw new IllegalStateException(logInfo + " 未连线");
    }

    private boolean isConnected() {
        if (GatewayUsage.MARKET == usage() && marketSpi != null) {
            return marketSpi.isConnected();
        } else if (GatewayUsage.TRADE == usage() && tradeSpi != null) {
            return tradeSpi.isConnected();
        }
        return false;
    }
}
