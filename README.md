# incidents-event-processor

Event processing service with in-memory queue (simulates Kafka consumer/producer pattern).

## Quick Start
```bash
docker-compose up -d --build
./load.sh
open http://localhost:3000
```

## API
- POST /api/events — publish single event
- POST /api/events/batch?count=100 — publish batch
- GET /api/events/status — produced, consumed, lag, queueSize
