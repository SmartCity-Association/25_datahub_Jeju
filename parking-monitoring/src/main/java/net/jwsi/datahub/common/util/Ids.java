package net.jwsi.datahub.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public final class Ids {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final AtomicInteger SEQ = new AtomicInteger();

    private Ids() {
    }

    public static String next(String prefix) {
        return prefix + "-" + LocalDateTime.now().format(TIME) + "-"
                + String.format("%02d", Math.floorMod(SEQ.getAndIncrement(), 100));
    }
}
