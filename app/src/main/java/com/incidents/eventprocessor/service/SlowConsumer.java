package com.incidents.eventprocessor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.ApplicationArguments;
import org.springframework.stereotype.Component;

/**
 * BUG: Consumer processing is 10x slower than producer rate.
 * Producer: 100 events/sec. Consumer: 10 events/sec (100ms per event).
 * Lag grows linearly. After 1 hour: 324K events behind.
 */
@Component @Primary
public class SlowConsumer extends EventConsumer {
    private static final Logger log = LoggerFactory.getLogger(SlowConsumer.class);
    private final EventQueue queue;
    public SlowConsumer(EventQueue queue) { super(queue); this.queue = queue; }

    @Override
    public void run(ApplicationArguments args) {
        Thread consumer = new Thread(() -> {
            while (true) {
                try {
                    String event = queue.poll(1000);
                    if (event != null) {
                        // BUG: 100ms per event (should be 10ms or use parallelism)
                        Thread.sleep(100);
                        queue.recordConsumed();
                    }
                } catch (Exception e) { queue.recordError(); }
            }
        }, "slow-consumer");
        consumer.setDaemon(true);
        consumer.start();
    }
}
