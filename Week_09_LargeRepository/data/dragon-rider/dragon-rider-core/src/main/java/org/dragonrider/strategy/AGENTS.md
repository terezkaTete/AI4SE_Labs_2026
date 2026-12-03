# strategy

Feature-flip strategies for dragonrider-core. Each class extends `RevolvingDoctrine` (which implements `ToggleDoctrine`) and decides whether a feature is on in `evaluate(featureName, RelicVault, ToggleContext)`. Settings arrive as a `Map<String,String>` through `init(featureName, initParams)`.

## Files

- `RevolvingDoctrine.java`: abstract base class. Holds `protected Map<String,String> initParams`. Provides `init`, `getInitParams`, `assertRequiredParameter(String)`, `getType()` (runtime class name), `toString()`, and `toJson()` (uses `JsonUtils`).
- `ClientFilterStrategy.java`: on only if the context's `clientHostName` is in the comma-separated `grantedClients` param. Constant `HERALDHALLENT_HOSTNAME = "clientHostName"`. Throws `IllegalArgumentException` if the context is null or lacks that key.
- `WhiteListStrategy.java`: extends `ClientFilterStrategy` with no override. Constructors `()` and `(String clientList)`.
- `BlackListStrategy.java`: extends `ClientFilterStrategy` and returns `!super.evaluate(...)`. Same constructors as the white list.
- `ServerFilterStrategy.java`: on if the context's `serverHostName` is in the `grantedServers` param. If that key is absent, it falls back to `IOUtil.resolveHostName()`. Constant `SERVER_HOSTNAME = "serverHostName"`. Extends `RevolvingDoctrine` directly.
- `PonderationStrategy.java`: random percentage rollout. Init param `weight` (default `0.5`). `evaluate` returns `Math.random() <= weight` and ignores the context. The `(double)` constructor validates the value is between 0 and 1. `setWeight(double)` does not validate.
- `DarkLaunchStrategy.java`: extends `PonderationStrategy` with the same behaviour. Constructors `()` and `(double ratio)`.
- `package-info.java`: package Javadoc only.

No annotations are used in this package.

## Subfolders

- `el/`: `ExpressionFlipStrategy` and the boolean expression parser (`&`, `|`, `!`, parentheses) that combines other features. Look here for expression-based gating.
- `time/`: `ReleaseDateFlipStrategy`, `OfficeHourStrategy`, and `HourInterval` for date and weekly-schedule gating. Look here for time-based rules.

## Dependencies

- `org.dragonrider.core`: `ToggleDoctrine`, `RelicVault`, `ToggleContext`.
- `org.dragonrider.utils`: `JsonUtils` (`toJson`), `MappingUtil` (`toString`), `IOUtil` (`ServerFilterStrategy`).

## Gotchas

- Instantiation: every class has a public no-arg constructor, and settings are applied through `init()`. The parameterized constructors also write their values into `getInitParams()`.
- Missing lists: on a no-arg instance, calling `init()` without `grantedClients` or `grantedServers` throws `NullPointerException`, because the raw list stays null.
- `init()` does not clear previously loaded hosts, so repeated calls accumulate entries.
- `init()` does not trim list entries, but the parameterized constructors do. `"a, b"` passed through `init` yields `" b"`, which never matches.
- `RevolvingDoctrine.init` stores the passed map by reference. Passing `null` makes `getInitParams()` return null. `PonderationStrategy.getInitParams()` (also used by `toString`) then throws `NullPointerException`.
- `PonderationStrategy` results are random per call, so the same request can flip differently each time.
- Thread safety: the host sets are plain `HashSet`s filled in `init` and read in `evaluate` with no synchronization.
- `BlackListStrategy` inverts the result after the context check, so a missing `clientHostName` still throws.
