package com.starquant.admin.config;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class SseSessionManager {

    private static final Map<String, SseEmitter> sessionMap = new ConcurrentHashMap<>();

    private final long timeout;

    public SseSessionManager() {
        this(30_000L);
    }

    public static Map<String, SseEmitter> sessionMap() {
        return sessionMap;
    }

    public static void removeSession(String id) {
        if (sessionMap.containsKey(id)) {
            sessionMap.remove(id).complete();
        }
    }

    public SseEmitter connect(String id) {
        removeSession(id);

        SseEmitter sseEmitter = new SseEmitter(timeout);
        sseEmitter.onCompletion(() -> onCompletion(id));
        sseEmitter.onTimeout(() -> onTimeout(id));
        sseEmitter.onError((err) -> onError(id, err));

        sessionMap.put(id, sseEmitter);
        return sseEmitter;
    }

    @SneakyThrows
    public void send(String id, String text) {
        SseEmitter sseEmitter = sessionMap.get(id);
        if (Objects.nonNull(sseEmitter)) {
            sseEmitter.send(text);
        } else {
            throw new IllegalArgumentException("Session " + id + " not found");
        }
    }

    public void close(String id) {
        log.info("Session {} close", id);
        removeSession(id);
    }

    public void onCompletion(String id) {
        log.info("Session {} onCompletion", id);
        close(id);
    }

    public void onTimeout(String id) {
        log.warn("Session {} onTimeout {} ms", id, timeout);
        close(id);
    }

    public void onError(String id, Throwable t) {
        log.error("Session " + id + " onError", t);
        if (sessionMap.containsKey(id)) {
            sessionMap.remove(id).completeWithError(t);
        }
    }
}
