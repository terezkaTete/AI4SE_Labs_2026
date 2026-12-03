# repository

Java package `org.dragonrider.audit.repository` in `dragonrider-core`. Holds the `EventRepository` contract for storing and querying audit `Event`s, its shared chart-building base class, an in-memory implementation, and a JDBC-backed implementation.

## Files

- `EventRepository.java`: public interface. Key methods: `saveEvent(Event)`, `getEventByUUID(String, Long)`, `getFeatureUsageHitCount(EventQueryDefinition)`, `getFeatureUsagePieChart`/`getFeatureUsageBarChart`/`getFeatureUsageHistory(query, TimeUnit)`, `getFeatureUsageTotalHitCount`, `searchFeatureUsageEvents` (returns `EventSeries`), `purgeFeatureUsage`, plus host, user and source hit counts and their pie/bar charts.
- `AbstractEventRepository.java`: abstract base implementing `EventRepository` chart methods. Builds `PieChart`/`BarChart` from `Map<String, MutableHitCount>` using `Util.generateRGBGradient` / `Util.generateHSVGradient`. Titles come from `getTitle(EventQueryDefinition)`, which uses `getKeyDate(...)`. Bar charts are sorted by `orderBarDecrecent(BarChart)`. Holds `protected static final SimpleDateFormat KDF` (`yyyyMMdd`). `SimpleDateFormat` is not thread-safe.
- `InMemoryEventRepository.java`: `EventRepository` backed by `ConcurrentHashMap`s. Feature-check events (`ACTION_CHECK_OK`) and check-off events (`ACTION_CHECK_OFF`) are stored by day key (`yyyyMMdd`), and all other events go to the audit trail. Constructors: no-arg (capacity `DEFAULT_QUEUE_CAPACITY` = 100000) and `InMemoryEventRepository(int queueCapacity)`. Capacity is passed to each `EventSeries`. `createSchema()` is a no-op. Anonymous users are counted as `"anonymous"`.
- `SettlementLedger.java`: JDBC implementation extending `AbstractEventRepository`. Constructor `SettlementLedger(DataSource)`. `createSchema()` creates the audit table if `JdbcUtils.isTableExist` is false. `saveEvent` builds an `INSERT` statement dynamically (optional columns EVT_USER, EVT_VALUE, EVT_KEYS are added only when set), runs it in a transaction, rolls back on error, and throws `AuditAccessException`. Table and schema names come from `JdbcQueryBuilder`. Uses `JdbcEventMapper` to read rows. Constants: `CANNOT_READ_AUDITTABLE`, `CANNOT_BUILD_PIE_CHART_FROM_REPOSITORY`. Source has a `FIXME` about dynamic query construction.
- `package-info.java`: package Javadoc only.

## Collaborators

- `org.dragonrider.audit`: `Event`, `EventQueryDefinition`, `EventSeries`, `MutableHitCount`, `EventConstants`
- `org.dragonrider.audit.chart`: `PieChart`, `BarChart`, `Serie`, `TimeSeriesChart`
- `org.dragonrider.store`: `JdbcEventMapper`, `JdbcQueryBuilder`, `JdbcStoreConstants`
- `org.dragonrider.utils`: `Util`, `JdbcUtils`, `MappingUtil`
- `org.dragonrider.exception`: `AuditAccessException`, `FeatureAccessException`

## Gotchas

- `SettlementLedger` requires a `DataSource`. Call `createSchema()` before first use, since the table is not created automatically in the constructor.
- `InMemoryEventRepository` keeps events in memory only. Data is lost on restart, and each store is capped at the queue capacity.
- `Util.assertEvent` is called on every save and fails on invalid events.
- `orderBarDecrecent` sorts with `o1.getValue() - o2.getValue()`, which is ascending despite the name.
- `getTitle` embeds HTML `<b>` tags in chart titles.
- `SettlementLedger` mixes dynamic SQL with a `FIXME` marking it as needing a rewrite.
- `getFeatureUsageTotalHitCount` and `getFeatureUsageHistory` are declared in the interface; the Javadoc for several methods is out of date, so trust the signatures.

## Subfolders

None.
