# BatchScheduler

A multithreaded freight shipment dispatcher built as a learning exercise for Java concurrency.

500 shipments are loaded from a SQLite database, dispatched in parallel across a 16-thread pool, and summarized in a final report. Each shipment simulates real processing time (300-3000ms), so running them sequentially would take around 10 minutes - the thread pool brings that down to about 90 seconds.

## Concepts used

- `ExecutorService` with a fixed thread pool
- `Callable` / `Future` for returning results from worker threads
- `invokeAll` to submit all tasks and block until completion
- Carrier assignment logic based on cargo type and weight
- Wall-time vs cumulative-time comparison to show the threading speedup

## Project structure

```
src/main/java/org/batchscheduler/
  Main.java                        - loads shipments and kicks off the scheduler
  config/DatabaseConfig.java       - SQLite setup, runs schema + seed SQL
  model/Shipment.java              - shipment domain object
  model/ShipmentResult.java        - dispatch result per shipment
  model/ShipmentReport.java        - final summary (dispatched count, wall time, avg time)
  repository/ShipmentRepository.java - JDBC repo (fetchPending, markDispatched, markFailed)
  threads/BatchScheduler.java      - submits tasks to the thread pool and collects results
  threads/ShipmentTask.java        - Callable that assigns a carrier and simulates processing
```

## Running

```bash
./gradlew run
```
