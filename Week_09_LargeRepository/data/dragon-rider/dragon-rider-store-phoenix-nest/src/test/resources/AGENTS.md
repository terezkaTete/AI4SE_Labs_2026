# resources

Test resources for the `dragon-rider-store-phoenix-nest` module. This folder holds XML configuration used by tests: a DragonRider feature-toggle definition, a Logback logging config, and an empty Spring test application context.

## Important files

- `dragon-rider.xml` - Feature definition file in the `http://www.dragon-rider.org/schema/dragon-rider` namespace (schema `dragon-rider-1.2.0.xsd`). Defines:
  - `<feature uid="AwesomeFeature" enable="true">` and `first` (enabled, role `USER`), `second` (disabled, role `USER`) inside `GRP0`.
  - `GRP1` contains `forth` (enabled, with `<flipstrategy class="org.dragon-rider.strategy.el.ExpressionFlipStrategy">` and param `expression` = `third | second`, roles `ADMINISTRATOR`, `BETA-TESTER`) and `third` (disabled, same roles).
  - Feature `uid` values are the keys used in code when checking toggles.
- `logback.xml` - Logback config. A `ConsoleAppender` named `STDOUT` with pattern `%d{HH:mm:ss.SSS} %-5level %class{0} - %msg%n`. Root level `WARN`; `org.springframework` logger at `WARN`. Logback picks this up from the classpath automatically unless overridden.
- `test-phoenix-nest-applicationContext.xml` - Spring application context for tests. Contains only the license header and no beans; it is a placeholder that test code can import or extend.

## Gotchas

- `dragon-rider.xml` is loaded from the classpath by the DragonRider runtime. Its file name and the `uid` values must match what tests and the Phoenix Nest store expect.
- The `ExpressionFlipStrategy` expression `third | second` refers to feature `uid`s in this same file. Renaming those features breaks the expression.
- Roles in `<security>` must match the role names used by the security configuration under test (`USER`, `ADMINISTRATOR`, `BETA-TESTER`).
- The license headers name different modules (`dragon-rider-core`, `dragon-rider-security-spring`, `dragon-rider-cache-phoenix-nest`). These are copied headers and do not indicate which module uses the file.
- The Spring context file is empty of beans. Add beans to it only if the tests need them, and do not assume any are present.
