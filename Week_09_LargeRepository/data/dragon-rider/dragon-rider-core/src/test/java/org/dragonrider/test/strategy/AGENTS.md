# strategy

Unit tests for the toggle strategies in `dragonrider-core`: client and server filters, ponderation (weighted random), office hours, and release-date flips. Most tests extend `AbstractDragonRiderTest`, load a named XML config in `initDragonRider()`, and use its `dragonrider` field, `F1`, and `FEATURE_NEW` constants.

## Files

- `ClientFilterStrategyTest.java`: Whitelist and blacklist client-host tests. Uses feature `F1` from `test-clientFilterStrategy.xml` and passes `ClientFilterStrategy.HERALDHALLENT_HOSTNAME` in a `ToggleContext`. Also builds `ClientFilterStrategy`, `WhiteListStrategy`, `BlackListStrategy`, and `ServerFilterStrategy("serv1,serv2")` directly, calls `init(name, params)` and `evaluate(name, vault, context)`, and checks `toJson()`.
- `OfficeHourStrategyTest.java`: Tests `OfficeHourStrategy` on feature `first` from `test-strategy-officehour.xml`. A helper puts a `Calendar` under `OfficeHourStrategy.OVERRIDE_DATE` to simulate dates and hours. Covers Mondays, Saturdays, Sundays, public holidays, and special openings. Also tests `HourInterval` construction and invalid input.
- `PonderationStrategyTest.java`: Tests features `pond_Null`, `pond_0`, `pond_1`, and `pond_6` from `test-ponderationStrategy-ok.xml`, using the `weight` init param. Also tests `PonderationStrategy.setWeight(double)` and `DarkLaunchStrategy` (a subclass with a `DarkLaunchStrategy(double)` constructor).
- `ReleaseDateFlipStrategyTest.java`: Tests `ReleaseDateFlipStrategy` on features `past1` (flipped) and `future1` (not flipped) from `test-releaseDateStrategyTest-ok.xml`. Covers the `String` and `Date` constructors, `setReleaseDate`, and `init` with the `releaseDate` param.
- `ServerFilterStrategyTest.java`: Tests `ServerFilterStrategy` on feature `F1` from `test-serverFilterStrategy.xml`, using `ServerFilterStrategy.SERVER_HOSTNAME`. `dev01` passes and `FEATURE_NEW` does not.

## Gotchas

- Each test class loads its XML config by name through `new DragonRider(String)`. Feature names in the tests must match definitions in those configs.
- `ClientFilterStrategyTest` expects `IllegalArgumentException` when `check(F1)` is called with no `ToggleContext`, and when the context lacks the hostname key.
- `ClientFilterStrategyTest` calls `evaluate` with the literal key `"clientHostName"`. The `DragonRider` path uses the `HERALDHALLENT_HOSTNAME` constant.
- `assertRequiredParameter("f2")` throws `IllegalArgumentException` when the param is absent. The test calls `init` with `null` and with an empty map first.
- `PonderationStrategy` with weight `0.6` is random. `testExpressionCustom` runs 1000 checks and asserts that both outcomes occur. Weight `0.0` never flips and `1.0` always flips.
- `test-ponderationStrategy-ko.xml` makes `new DragonRider(...)` throw `IllegalArgumentException`.
- `ReleaseDateFlipStrategy` accepts date strings such as `"2016-01-01-12:00"`. An invalid string, from the constructor or from `init` with `releaseDate`, throws `IllegalArgumentException`.
- `ReleaseDateFlipStrategy.evaluate` is called with `null` vault and `null` context in these tests.
- `OfficeHourStrategy` day params are `monday` through `sunday`, plus `publicHolidays` (`2015-01-01,...`) and `specialOpenings` (`[08:00-12:00]@2015-01-01;...`). Test helpers set only year, month, day, hour, and minute, and other `Calendar` fields keep their current values.
- `HourInterval` throws `IllegalArgumentException` for malformed input (`"ksqjhdsqkjhdlh"`, or `"10000"`/`"1000"` as from/to). The test `new HourInterval("18:00-12:00")` expects no exception.

## Subfolders

- `el/`: Tests for the EL expression strategy (`ExpressionFlipStrategy`, `ExpressionParser`, `ExpressionNode`). Read it when working on expression-based toggles.
