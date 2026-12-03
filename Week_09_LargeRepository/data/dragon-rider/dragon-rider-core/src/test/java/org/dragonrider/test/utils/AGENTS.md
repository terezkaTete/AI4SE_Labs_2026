# utils

Test classes and test helpers for the `org.dragonrider.utils` and related utility classes in dragonrider-core. Most tests exercise utility methods directly, use reflection to cover private constructors, or raise exceptions from other modules for coverage.

## Files
- `ExceptionsTest.java` - Raises `FeatureAccessException`, `PropertyAccessException`, `AuditAccessException`, `FeatureNotFoundException` and calls `EventRejectedExecutionHandler.rejectedExecution(Thread, ThreadPoolExecutor)`. Uses `EventRejectedExecutionHandler.setMock(boolean)` and `PublisherThreadFactory`.
- `FeatureJsonMarshallTest.java` - Checks that `Feature` is Jackson-serializable and that `Feature.toJson()` matches Jackson output (the comparison test is `@Ignore`d). Loads `dragonrider.xml` via `new DragonRider("dragonrider.xml")` and features `F1`-`F4` from `TestConstantsDragonRider`. Covers private constructors of `MappingUtil`, `Util`, `JsonUtils`, `JdbcUtils`.
- `GenerationUtilTest.java` - Tests `GeneratorUtils.generateInterfaceConstantsSource`, `generateInterfaceConstantFile` (writes to `./target`), and `exportInterfaceConstants`. Expects `IllegalArgumentException` on null input.
- `IOUtilsTest.java` - Tests `IOUtil` via `Util.instanciatePrivate(IOUtil.class)`, `IOUtil.setUseInetAddress(boolean)`, `IOUtil.isUseInetAddress()`, `IOUtil.resolveHostName()`.
- `JdbcTestHelper.java` - Static helper (private constructor). `createInMemoryHQLDataSource()` returns a commons-dbcp `BasicDataSource` for HSQLDB in-memory (`jdbc:hsqldb:mem:.`, user `sa`, pool max 3 / idle 2 / initial 2). `initDBSchema(DataSource, boolean dropTable)` runs `src/main/resources/schema-drop.sql` (if `dropTable`), `schema-ddl.sql`, and `src/test/resources/ff-store.sql`.
- `MappingUtilsTest.java` - Tests `MappingUtil` (`fromMap`, `toMap`, `mapPropertyType`, `mapSimpleType`, `instanceToggleDoctrine`), `JsonUtils` (`permissionsAsJson`, `customPropertiesAsJson`, `cacheJson`), `Util` assertions, and `JdbcUtils.rollback`.
- `SqlScriptRunner.java` - Test-only SQL script executor adapted from iBATIS ScriptRunner. Constructor `SqlScriptRunner(Connection, boolean autoCommit, boolean stopOnError)`; `runScript(Reader)` executes statements split by `;` (lines starting with `--` are echoed as comments). Wraps non-IO/SQL errors in `FeatureAccessException`.
- `UtilTest.java` - Tests `Util` (`hasLength`, `isValidClass`, `assertNotNull`, `assertHasLength`, `assertNotEmpty`, `set`, `list`, `join`, `isCollection`, `asCollection`, `getKeysByValue`, `getFirstKeyByValue`, `generateHSVGradient`, `generateRGBGradient`, `getColorsGradient`) and reflection-based instantiation of `JdbcStoreConstants`, `EventConstants`, `DragonRiderWebConstants`, `TimeUtils`.

## Gotchas
- Several tests use reflection (`getDeclaredConstructor` + `setAccessible(true)`) to instantiate private constructors only for coverage. Do not treat them as behavioral tests.
- `JdbcTestHelper.initDBSchema` resolves script paths relative to the working directory, so run tests from the module root (`dragon-rider-core`), not from a subfolder.
- `GenerationUtilTest` writes a generated file into `./target`.
- `ExceptionsTest.testExceptionHandlerInterrupted` toggles the global `EventRejectedExecutionHandler.setMock(true/false)`; it can affect other tests running in the same JVM if they fail before resetting it.
- `FeatureJsonMarshallTest` depends on `dragonrider.xml` and `TestConstantsDragonRider`; `testMarshaller` and `marshallOfficeHourToggleDoctrine` are `@Ignore`d.
- `FeatureJsonMarshallTest` header says `dragonrider-web` while the module is `dragonrider-core`; the license header is otherwise identical.
