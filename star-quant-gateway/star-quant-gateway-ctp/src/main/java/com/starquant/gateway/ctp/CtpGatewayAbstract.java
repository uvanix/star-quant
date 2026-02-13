package com.starquant.gateway.ctp;

import com.starquant.core.constant.ConnectionState;
import com.starquant.core.gateway.MarketGateway;
import com.starquant.core.gateway.TradeGateway;
import com.starquant.core.model.Gateway;
import com.starquant.core.util.SmartConnector;
import lombok.Getter;
import lombok.Setter;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public abstract class CtpGatewayAbstract implements MarketGateway, TradeGateway {

    public final Gateway gateway;
    @Setter
    @Getter
    public ConnectionState state = ConnectionState.DISCONNECTED;

    public CtpGatewayAbstract(Gateway gateway) {
        this.gateway = gateway;
    }

    public Gateway gateway() {
        return gateway.setState(state);
    }

    protected static void copyURLToFile(String targetDir, URL sourceURL) throws IOException {
        File orginFile = new File(sourceURL.getFile());
        File targetFile = new File(targetDir + File.separator + orginFile.getName());
        if (!targetFile.getParentFile().mkdirs()) {
            Files.deleteIfExists(targetFile.toPath());
        }
        try (InputStream inputStream = sourceURL.openStream()) {
            Files.copy(inputStream, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            targetFile.deleteOnExit();
        }
    }

    public File flowTempFile(String api) throws IOException {
        String envTmpDir = System.getProperty("java.io.tmpdir");
        String tempFilePath = envTmpDir + File.separator + "ctp" + File.separator + api
            + File.separator + "CTP_FLOW_TEMP" + File.separator + usage().name() + "_" + gatewayId();
        File tempFile = new File(tempFilePath);
        File parentFile = tempFile.getParentFile();
        if (parentFile.exists()) {
            return tempFile;
        }
        if (parentFile.mkdirs()) {
            return tempFile;
        }
        throw new IOException("Cannot create directory '" + parentFile + "'.");
    }

    public String bestEndpoint(List<String> hosts) {
        SmartConnector smartConnector = new SmartConnector(hosts);
        return smartConnector.bestEndpoint();
    }
}
