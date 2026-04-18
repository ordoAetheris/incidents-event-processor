# Event Processor — Production Incidents

| # | Ветка | Симптом | Сложность |
|---|-------|---------|-----------|
| 01 | `incident/01-busy-wait` | CPU 100% на consumer thread, fan noise | ★★☆ |
| 02 | `incident/02-string-concat-alloc` | GC pressure, allocation rate 2GB/min | ★★☆ |
| 03 | `incident/03-consumer-lag` | Lag grows linearly, events delayed 30min | ★☆☆ |
| 04 | `incident/04-oom-accumulate` | OOM: consumer accumulates results in List | ★★☆ |
| 05 | `incident/05-gc-pause-rebalance` | GC pause → consumer timeout → rebalance storm | ★★★ |
