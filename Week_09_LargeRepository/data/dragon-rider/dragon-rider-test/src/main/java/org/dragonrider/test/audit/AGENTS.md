# audit

Shared JUnit 4 base class for testing the audit `EventRepository`. Concrete test classes extend it and supply the repository under test through `initRepository()`. This folder has no subfolders. The listing shows only the file below, and the source was truncated, so some tests are not described.

## Files

- `EventRepositoryTestSupport.java`: abstract class `EventRepositoryTestSupport` with shared `@Test` methods for `EventRepository`.
  - Fields: `dragonrider` (`DragonRider`), `features` (`ArrayList<Feature>`), `repo` (`EventRepository`), `publisher` (`EventPublisher`).
  - `@Before setUp()`: creates `new DragonRider()`, sets an `InMemoryRelicVault` and an `InMemoryPropertyStore` (both built from `"test-dragonrider-features.xml"`), calls `setEventRepository(initRepository())`, then assigns `repo`.
  - `protected abstract EventRepository initRepository()`: the only hook subclasses must implement.
  - Event helpers:
    - `generateFeatureUsageEvent(uid[, timestamp])` builds `Event(SOURCE_JAVA, TARGET_FEATURE, uid, ACTION_CHECK_OK)`.
    - `generateRandomFeatureUsageEvent(...)` sets a random timestamp in the given range.
    - `populateRepository(from, to, totalEvent)` calls `repo.saveEvent(...)` in a loop.
  - Tests:
    - `testSaveEventUnit`: saves one event and checks `getFeatureUsageTotalHitCount`.
    - `testSaveEventNull`: expects `IllegalArgumentException`.
    - `testSaveAuditTrail`: checks `getAuditTrail` size.
    - `testFeatureUsageBarCharts`: uses `BarChart` and `TimeSeriesChart`. The rest of the file is truncated.
  - Collaborators: `org.dragonrider.audit` (`Event`, `EventConstants`, `EventPublisher`, `EventQueryDefinition`, `EventSeries`, `MutableHitCount`), `org.dragonrider.audit.repository.EventRepository`, `org.dragonrider.audit.chart` (`BarChart`, `TimeSeriesChart`), `org.dragonrider.store.InMemoryRelicVault`, `org.dragonrider.property.store.InMemoryPropertyStore`, `org.dragonrider.utils.Util`.

## Gotchas

- Subclasses must implement `initRepository()`. `setUp()` calls it before every test, so each test gets a fresh repository.
- The `@Test` methods live in an abstract class, so they run once for each concrete subclass.
- `features` is never assigned in the visible code. `generateRandomFeatureUsageEvent(long, long)` calls `Util.getRandomElement(features)`, so a subclass must populate `features` first, or this will fail (likely with a NullPointerException).
- Tests call `Thread.sleep(100)` or `Thread.sleep(200)` after `saveEvent` before querying. This suggests saved events may not be visible immediately, and the tests may be timing-sensitive on slow machines.
- Query windows are built from `System.currentTimeMillis()` with small offsets (for example `start - 20` and `start - 200`). Random timestamps make results depend on the clock.
