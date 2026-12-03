# oraclebrew

Adapter package that plugs the JBoss OracleBrew (Drools) rule engine into DragonRider as a `ToggleDoctrine`. Feature toggle decisions are made by DRL/kmodule rules that read a request fact and set its `toggled` flag.

## Files

- **DragonRiderOracleBrewToggleDoctrine.java**: `ToggleDoctrine` (extends `org.dragonrider.strategy.RevolvingDoctrine`) that delegates evaluation to the engine.
  - Constants: `KEY_BASE_NAME = "basename"`, `KEY_RULES_FILES = "ruleFiles"`.
  - Constructors: no-arg (for dependency injection), `(String baseName)`, `(Set<String> files)`. Each initializes the static service if it is not yet initialized.
  - `init(String featureName, Map<String,String> initParam)`: XML/feature-system entry point. Calls `super.init`, then initializes the service from `basename`, or from `ruleFiles` (comma-separated), or throws `IllegalArgumentException`.
  - `getInitParams()`: returns the init map (used for JSON serialization).
  - `evaluate(...)`: the rule-driven decision (body partly truncated in source).
- **DragonRiderOracleBrewService.java**: `final` singleton holding one static `KieSession`.
  - `static synchronized boolean isInitialized()`, `static synchronized DragonRiderOracleBrewService getInstance()` (throws `IllegalStateException` if not initialized).
  - `static synchronized void initFromBaseName(String baseName)`: uses `KieServices`, `newKieClasspathContainer()` and `newKieSession(baseName)`. Requires `META-INF/kmodule.xml` with a `ksession` of that name. Throws `IllegalArgumentException` if the session is not found.
  - `static synchronized void initFromRulesFiles(Set<String> ruleFiles)`: builds a session from DRL files via `KieHelper`, with `ClockType.PSEUDO_CLOCK` and `EventProcessingOption.STREAM`.
  - `public boolean evaluate(DragonRiderOracleBrewRequest request)`: runs rules against the request.
- **DragonRiderOracleBrewRequest.java**: Bean used as the OracleBrew fact.
  - Constructor `(String featName, RelicVault store, ToggleContext ctx)`.
  - Properties: `featureName`, `relicVault` (getter `getRelicVault`), `executionContext`, `toggled` (`isToggled`/`setToggled`), `evaluated` (`isEvaluated`/`setEvaluated`).
- **package-info.java**: package Javadoc only.

## Dependencies

- `org.dragonrider.core`: `ToggleContext`, `ToggleDoctrine`, `RelicVault`.
- `org.dragonrider.strategy.RevolvingDoctrine`.
- `org.oraclebrew.core.ClockType` (note: a different package root from the rest of the code).
- Kie/Drools APIs and SLF4J.

## Gotchas

- **Global singleton**: the engine is a single static session shared by all features. The first `initFromBaseName`/`initFromRulesFiles` call wins. Later doctrine constructors or `init` calls do not reinitialize it, so their configuration is silently ignored.
- **Init order**: `init` only reads config when the service is not yet initialized. Constructors initialize the service eagerly.
- **Comma-separated rule files**: `init` splits `ruleFiles` on `,`, so DRL paths must not contain commas.
- **Required config**: without `basename` or `ruleFiles` in the init params, `init` throws if the service is uninitialized.
- **Request as fact**: rules must match `DragonRiderOracleBrewRequest(featureName == ..., evaluated == false)` and set `toggled`/`evaluated` via `modify`. The sample rule in the class Javadoc references `store`, but the request has no such property. Use `relicVault`.
- **Logger quirk**: `DragonRiderOracleBrewService` logs under `DragonRiderOracleBrewToggleDoctrine.class`.
- **Thread-safety**: only the initialization and `getInstance` methods are `synchronized`. The shared stateful `KieSession` is not guarded by the class itself.
