package com.incidents.eventprocessor.service;

import io.micrometer.core.instrument.*;
import org.springframework.stereotype.Component;

import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * In-memory event queue — simulates Kafka topic.
 * Producer publishes events, Consumer processes them.
 */
@Component
public class EventQueue {

    private final BlockingQueue<String> queue = new LinkedBlockingQueue<>(10_000);
    private final AtomicLong produced = new AtomicLong(0);
    private final AtomicLong consumed = new AtomicLong(0);
    private final AtomicLong errors = new AtomicLong(0);

    public EventQueue(MeterRegistry registry) {
        Gauge.builder("event_queue_size", queue, BlockingQueue::size).register(registry);
        Gauge.builder("event_consumer_lag", this, eq -> eq.produced.get() - eq.consumed.get()).register(registry);
    }

    public boolean publish(String event) {
        boolean ok = queue.offer(event);
        if (ok) produced.incrementAndGet();
        return ok;
    }

    public String poll(long timeoutMs) throws InterruptedException {
        return queue.poll(timeoutMs, TimeUnit.MILLISECONDS);
    }

    public void recordConsumed() { consumed.incrementAndGet(); }
    public void recordError() { errors.incrementAndGet(); }

    public long getProduced() { return produced.get(); }
    public long getConsumed() { return consumed.get(); }
    public long getLag() { return produced.get() - consumed.get(); }
    public int getQueueSize() { return queue.size(); }
}
