package com.incidents.eventprocessor.controller;

import com.incidents.eventprocessor.service.EventQueue;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class EventController {

    private final EventQueue queue;

    public EventController(EventQueue queue) {
        this.queue = queue;
    }

    @PostMapping("/events")
    public Map<String, Object> publish(@RequestBody Map<String, String> body) {
        String event = body.getOrDefault("event", "default-event");
        boolean ok = queue.publish(event);
        return Map.of("published", ok, "queueSize", queue.getQueueSize());
    }

    @PostMapping("/events/batch")
    public Map<String, Object> publishBatch(@RequestParam(defaultValue = "100") int count) {
        int published = 0;
        for (int i = 0; i < count; i++) {
            if (queue.publish("batch-event-" + i)) published++;
        }
        return Map.of("requested", count, "published", published, "queueSize", queue.getQueueSize());
    }

    @GetMapping("/events/status")
    public Map<String, Object> status() {
        return Map.of(
            "produced", queue.getProduced(),
            "consumed", queue.getConsumed(),
            "lag", queue.getLag(),
            "queueSize", queue.getQueueSize()
        );
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "event-processor");
    }
}
