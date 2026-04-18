package com.incidents.eventprocessor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Event Consumer — processes events from queue in background thread.
 * Clean version: proper polling with timeout, no busy wait.
 */
@Component
public class EventConsumer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(EventConsumer.class);
    private final EventQueue queue;
    private volatile boolean running = true;

    public EventConsumer(EventQueue queue) {
        this.queue = queue;
    }

    @Override
    public void run(ApplicationArguments args) {
        Thread consumer = new Thread(() -> {
            log.info("Event consumer started");
            while (running) {
                try {
                    String event = queue.poll(1000); // block up to 1 sec
                    if (event != null) {
                        processEvent(event);
                        queue.recordConsumed();
                    }
                } catch (Exception e) {
                    queue.recordError();
                    log.error("Consumer error: {}", e.getMessage());
                }
            }
        }, "event-consumer");
        consumer.setDaemon(true);
        consumer.start();
    }

    private void processEvent(String event) {
        // Simulate processing: 10ms per event
        try { Thread.sleep(10); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public void stop() { running = false; }
}
