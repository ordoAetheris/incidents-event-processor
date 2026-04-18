package com.incidents.eventprocessor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;
import java.util.*;

/**
 * BUG: Consumer accumulates all processed events in memory List.
 * "For the daily report" — but List never cleared.
 * After 1M events: OOM.
 */
@Component @Primary
public class AccumulatingConsumer extends EventConsumer {
    private static final Logger log = LoggerFactory.getLogger(AccumulatingConsumer.class);
    private final EventQueue queue;
    // BUG: grows forever, never cleared
    private final List<String> processedEvents = new ArrayList<>();

    public AccumulatingConsumer(EventQueue queue) { super(queue); this.queue = queue; }

    @Override
    public void run(ApplicationArguments args) {
        Thread consumer = new Thread(() -> {
            while (true) {
                try {
                    String event = queue.poll(1000);
                    if (event != null) {
                        processedEvents.add("processed:" + event + ":" + System.currentTimeMillis());
                        queue.recordConsumed();
                        if (processedEvents.size() % 10000 == 0) {
                            log.info("Accumulated {} events in memory", processedEvents.size());
                        }
                    }
                } catch (Exception e) { queue.recordError(); }
            }
        }, "accumulating-consumer");
        consumer.setDaemon(true);
        consumer.start();
    }
}
