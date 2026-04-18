#!/bin/bash
BASE_URL=${1:-http://localhost:8080}
DURATION=${2:-60}
echo "Event processor load: publishing events for ${DURATION}s"
END=$((SECONDS + DURATION))
COUNT=0
while [ $SECONDS -lt $END ]; do
  curl -s -X POST "$BASE_URL/api/events/batch?count=50" -o /dev/null
  COUNT=$((COUNT + 50))
  STATUS=$(curl -s "$BASE_URL/api/events/status" 2>/dev/null)
  echo "[$(date +%H:%M:%S)] Published: $COUNT, Status: $STATUS"
  sleep 1
done
echo "Done. Total published: $COUNT"
