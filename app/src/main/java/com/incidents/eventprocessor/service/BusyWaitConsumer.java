package com.incidents.eventprocessor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * BUG: Busy-wait consumer — polls queue in tight loop without blocking.
 *
 * Instead of queue.poll(timeout) (blocking), uses queue.poll(0) (non-blocking)
 * in a while(true) loop. When queue is empty — CPU 100% on spin.
 *
 * Symptoms in Grafana:
 * - process_cpu_usage = 100% (one core) even when queue is empty
 * - No events to process, but CPU is maxed
 * - Other threads starved for CPU time
 */
@Component
@Primary
public class BusyWaitConsumer extends EventConsumer {

    private static final Logger log = LoggerFactory.getLogger(BusyWaitConsumer.class);
    private final EventQueue queue;
    private volatile boolean running = true;

    public BusyWaitConsumer(EventQueue queue) {
        super(queue);
        this.queue = queue;
    }

    @Override
    public void run(ApplicationArguments args) {
        Thread consumer = new Thread(() -> {
            log.info("Busy-wait consumer started (BUG: spin loop)");
            while (running) {
                try {
                    // BUG: non-blocking poll → spin when queue empty → CPU 100%
                    String event = queue.poll(0); // 0 timeout = non-blocking!
                    if (event != null) {
                        processEvent(event);
                        queue.recordConsumed();
                    }
                    // BUG: no Thread.sleep, no backoff when queue empty
                    // Should be: queue.poll(1000) — block up to 1 sec
                } catch (Exception e) {
                    queue.recordError();
                }
            }
        }, "busy-wait-consumer");
        consumer.setDaemon(true);
        consumer.start();
    }

    private void processEvent(String event) {
        try { Thread.sleep(10); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
