package com.starquant.core.strategy.log;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.util.LogbackMDCAdapter;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;

import java.io.File;
import java.nio.charset.StandardCharsets;

public class StrategyLoggerFactory implements ILoggerFactory {

    private final LoggerContext context = new LoggerContext();

    public StrategyLoggerFactory(String strategyName, org.slf4j.event.Level logLevel) {
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setPattern("%d - %level - [%t][" + strategyName + "][%logger{10}] : %m%n");
        encoder.setCharset(StandardCharsets.UTF_8);
        encoder.setContext(context);
        encoder.start();

        context.setMDCAdapter(new LogbackMDCAdapter());

        String logPath = System.getProperty("LOG_PATH", "logs");
        RollingFileAppender<ILoggingEvent> rollingFileAppender = new RollingFileAppender<>();
        if (!rollingFileAppender.isStarted()) {
            rollingFileAppender.setContext(context);
            rollingFileAppender.setAppend(true);
            rollingFileAppender.setName(strategyName);
            rollingFileAppender.setFile(logPath + File.separator + strategyName + File.separator + "strategy.log");

            TimeBasedRollingPolicy<ILoggingEvent> rollingPolicy = new TimeBasedRollingPolicy<>();
            rollingPolicy.setFileNamePattern(
                logPath + File.separator + strategyName + File.separator + "strategy_%d{yyyy-MM-dd}.log");
            rollingPolicy.setMaxHistory(10);
            rollingPolicy.setContext(context);
            rollingPolicy.setParent(rollingFileAppender);
            rollingPolicy.start();
            rollingFileAppender.setRollingPolicy(rollingPolicy);

            rollingFileAppender.setEncoder(encoder);
            rollingFileAppender.start();
        }

        ch.qos.logback.classic.Logger rootLogger = context.getLogger(Logger.ROOT_LOGGER_NAME);
        rootLogger.setLevel(Level.valueOf(logLevel.name()));
        rootLogger.addAppender(rollingFileAppender);
    }

    @Override
    public Logger getLogger(String name) {
        return context.getLogger(name);
    }
}
