package com.starquant.core.util;

import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.InetAddress;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

@Slf4j
public class SmartConnector {

    private final List<Entry> hosts;
    private final ExecutorService executorService;

    public SmartConnector(List<String> hosts) {
        this.hosts = hosts.stream().map(Entry::new).toList();
        this.executorService = Executors.newVirtualThreadPerTaskExecutor();
    }

    public String bestEndpoint() {
        if (hosts.size() == 1) {
            return hosts.getFirst().endpoint;
        }
        for (Entry e : hosts) {
            e.reset();
            executorService.execute(e::test);
        }
        for (int i = 0; i < 50; i++) {
            if (hosts.stream().anyMatch(e -> e.delay < Integer.MAX_VALUE)) {
                return hosts.stream().sorted().findFirst().get().endpoint;
            }
            try {
                Thread.sleep(100);    //每100毫秒检测一次
            } catch (InterruptedException ex) {
                log.error(ex.getMessage(), ex);
            }
        }
        return hosts.getFirst().endpoint;
    }

    @EqualsAndHashCode
    private static class Entry implements Comparable<Entry> {

        private final String endpoint;
        private final int count = 3;
        private int delay = Integer.MAX_VALUE;

        Entry(String endpoint) {
            this.endpoint = endpoint;
        }

        @Override
        public int compareTo(Entry o) {
            return Integer.compare(delay, o.delay);
        }

        public void reset() {
            delay = Integer.MAX_VALUE;
        }

        public void test() {
            try {
                int[] testResults = new int[count];
                for (int i = 0; i < count; i++) {
                    InetAddress geek = InetAddress.getByName(endpoint);
                    long startTime = System.currentTimeMillis();
                    if (geek.isReachable(5000)) {
                        testResults[i] = (int) (System.currentTimeMillis() - startTime);
                    } else {
                        testResults[i] = 5000;
                    }
                }
                delay = IntStream.of(testResults).sum() / count;
                if (log.isDebugEnabled()) {
                    log.debug("{} 连线用时：{}毫秒", endpoint, delay);
                }
            } catch (IOException e) {
                log.error("无法测试端点: " + endpoint, e);
            }
        }
    }
}
