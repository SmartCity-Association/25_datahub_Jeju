package net.jwsi.datahub.common.lock;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import org.springframework.stereotype.Component;

@Component
public class ZoneLocks {
    private final Map<String, Object> locks = new ConcurrentHashMap<>();

    public <T> T run(String zoneId, Supplier<T> work) {
        Object lock = locks.computeIfAbsent(zoneId == null ? "" : zoneId, k -> new Object());
        synchronized (lock) {
            return work.get();
        }
    }
}
