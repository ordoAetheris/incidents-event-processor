package com.incidents.eventprocessor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;

/**
 * BUG: String concatenation in hot path → 2GB/min allocation rate → GC pressure.
 * Each event: builds log string via += in loop → O(n²) allocations.
 */
@Component @Primary
public class AllocatingConsumer extends EventConsumer {
    private static final Logger log = LoggerFactory.getLogger(AllocatingConsumer.class);
    private final EventQueue queue;
    public AllocatingConsumer(EventQueue queue) { super(queue); this.queue = queue; }

    @Override
    public void run(ApplicationArguments args) {
        Thread consumer = new Thread(() -> {
            while (true) {
                try {
                    String event = queue.poll(1000);
                    if (event != null) {
                        processWithAllocation(event);
                        queue.recordConsumed();
                    }
                } catch (Exception e) { queue.recordError(); }
            }
        }, "allocating-consumer");
        consumer.setDaemon(true);
        consumer.start();
    }

    private void processWithAllocation(String event) {
        // BUG: string concatenation in loop → O(n²) allocations
        String logLine = "";
        for (int i = 0; i < 500; i++) {
            logLine += "step-" + i + ":" + event + "|"; // new String on every +=
        }
        // logLine created and immediately discarded → GC pressure
        if (logLine.length() > 100000) log.trace("processed");
    }
}
