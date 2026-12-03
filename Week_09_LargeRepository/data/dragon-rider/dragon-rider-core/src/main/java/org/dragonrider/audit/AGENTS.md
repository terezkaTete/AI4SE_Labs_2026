# audit

Audit events for feature-toggle usage and property/vault changes in `dragonrider-core`. Classes here build, publish (asynchronously), and model `Event` records. Storage and queries live in `repository/`, chart beans in `chart/`, and store decorators that emit events in `proxy/`.

## Files

- `Event.java`: `Serializable`, `Comparable<Event>` audit record. Fields: `uuid`, `timestamp`, `duration`, `hostName`, `source`, `user`, `name`, `type`, `action`, `value`, plus `customKeys`. Key methods: `toJson()`, `put(key, value)`, `getKey(key)`, `getDate()`. The no-arg constructor sets `uuid`, `timestamp`, and `hostName` (via `IOUtil.resolveHostName()`).
- `EventBuilder.java`: fluent builder. `new EventBuilder(DragonRider)` sets `source` and `user` from `getAuthorizationsManager().getCurrentUserName()`. Methods: `feature`, `group`, `property`, `type`, `name`, `action`, `value`, `duration`, `build()`.
- `EventConstants.java`: `ACTION_*`, `TARGET_*`, `SOURCE_*`, `ATTRIBUTE_*` string constants. Private constructor.
- `EventPublisher.java`: submits an `EventWorker` to an `ExecutorService` and waits up to `submitTimeout` (default 2000 ms). Errors are swallowed. Constructors take `(EventRepository)`, `(queueCapacity, poolSize, repo[, submitTimeout])`, or `(repo, ExecutorService[, submitTimeout])`. Default pool: 4 threads, queue 100. `stop()` shuts down only executors it created.
- `EventWorker.java`: `Callable<Boolean>` that calls `saveEvent`. Retries up to `MAX_RETRY` = 3 with `RETRY_DELAY` = 500 ms.
- `EventQueryDefinition.java`: `Serializable` query. Time bounds `from`/`to` default to today's midnight through tomorrow's midnight (`TimeUtils`). Filters: `addFilterName/Action/Source/Host`. `match(Event)` checks each filter; an empty filter set matches everything.
- `EventRejectedExecutionHandler.java`: retries a rejected task once after sleeping 1 s. Static `setMock`/`isMock` exist for tests.
- `EventSeries.java`: `TreeSet<Event>` with a capacity cap. The no-arg constructor sets 100000. `add` returns false when full. `getAverageDuration()` divides as `long`, so the result is truncated, and it throws `ArithmeticException` when empty.
- `MutableHitCount.java`: final mutable int counter (`inc`, `incBy`, `get`).
- `PublisherThreadFactory.java`: names threads `dragonrider-monitoring-pool-N-thread-M`, non-daemon.
- `package-info.java`: package Javadoc only.

## Subfolders

- `chart/`: bean models for bar, pie, and time-series charts. Read when changing chart output or JSON.
- `proxy/`: `PropertyStoreAuditProxy` and `RelicVaultAuditProxy` decorators that publish events on writes. Read when auditing a store operation or debugging a missing event.
- `repository/`: `EventRepository` interface and its in-memory and JDBC (`SettlementLedger`) implementations. Read for storage, querying, or schema work.

## Gotchas

- Publishing is asynchronous and failures are silent. `EventPublisher.publish` catches all exceptions, so a missing event leaves no trace in the caller.
- `EventPublisher` waits up to `submitTimeout` for each submission, so a full queue can block the caller for up to 1 s per rejection plus the timeout.
- `Event.toJson()` does not escape values; quotes in `name` or `value` produce invalid JSON.
- `EventBuilder` has no default `source` or `user`: they are set only by the `DragonRider` constructor. The `EventBuilder()` constructor leaves them null.
- `EventQueryDefinition` defaults to today's window, so a query built without `setFrom`/`setTo` only covers today.
- `EventRejectedExecutionHandler.mock` is a static flag shared across all instances.
