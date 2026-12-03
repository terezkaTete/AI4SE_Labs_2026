# time

Time-based feature-flip strategies for dragonrider-core: release-date gating and weekly office-hour schedules, plus the `HourInterval` helper they use. The strategies extend `RevolvingDoctrine` (`org.dragonrider.strategy`) and are configured through `init(featureName, initParam)`.

## Files
- `ReleaseDateFlipStrategy.java`: flips on once the current time is after a release date. `init` requires the `releaseDate` param in `yyyy-MM-dd-HH:mm` format (`assertRequiredParameter`). `evaluate(...)` returns `new Date().after(releaseDate)`. Also has `setReleaseDate(Date)`, a public `SDF` format, and a public no-arg constructor for introspection. The `(String)` and `(Date)` constructors also write `releaseDate` into `getInitParams()`.
- `OfficeHourStrategy.java`: open during weekly time windows. Init params: `monday` through `sunday` (e.g. `08:00-12:00,13:30-18:00`), optional `publicHolidays` (comma-separated `yyyy-MM-dd`), and optional `specialOpenings` (`;`-separated entries like `[08:00-12:00]@yyyy-MM-dd`). Public `parseIntervalsExpression(String)` returns `List<HourInterval>`. Public constant `OVERRIDE_DATE = "overridedDate"`. The file was truncated when this was written, so check its remaining methods for the evaluation logic.
- `HourInterval.java`: `final` value class for an `HH:mm` to `HH:mm` window. Constructors take `()`, `(String "HH:mm-HH:mm")`, `(String from, String to)`, `(Date, Date)` or `(Calendar, Calendar)`. `init(String, String)` parses the bounds. `matches()` and `matches(Calendar)` test whether the time of day is strictly between the bounds. Getters and setters: `getFrom`/`setFrom`, `getTo`/`setTo`.
- `package-info.java`: package Javadoc only.

## Gotchas
- Required config: only `releaseDate` is enforced. For `OfficeHourStrategy`, a missing day param is passed as null and becomes an empty list.
- Bad input throws `IllegalArgumentException`. `HourInterval(String)` requires exactly one `-`. Unparseable times and dates are wrapped from `ParseException`. `specialOpenings` entries without exactly one `@` fail.
- Reversed bounds are silently swapped, in both `init` and the `Date`/`Calendar` constructors.
- `OfficeHourStrategy` strips the first and last character from the part before `@`, assuming it is bracketed. Unbracketed input is not validated.
- `HourInterval.matches(Calendar)` mutates the stored `from`/`to` Calendars, setting their YEAR and DAY_OF_YEAR to the argument's. Results depend on the argument, and the stored state changes on each call.
- Comparisons are strict (`before`/`after`), so a time exactly on a boundary does not match.
- Thread safety: `HourInterval.SDF_HOUR`, `OfficeHourStrategy.SDF_DATE`, and `ReleaseDateFlipStrategy.SDF` are shared static `SimpleDateFormat` instances, which are not thread-safe. The schedule maps and lists are filled in `init` and are not synchronized.
- `ReleaseDateFlipStrategy` parses and formats with the JVM default time zone.
