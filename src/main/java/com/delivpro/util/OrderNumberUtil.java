// util/OrderNumberUtil.java
package com.delivpro.util;

import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class OrderNumberUtil {

    private final AtomicInteger counter = new AtomicInteger(0);
    private String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

    public synchronized String generate() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        if (!today.equals(currentDate)) {
            currentDate = today;
            counter.set(0);
        }
        return String.format("ORD-%s-%04d", today, counter.incrementAndGet());
    }
}