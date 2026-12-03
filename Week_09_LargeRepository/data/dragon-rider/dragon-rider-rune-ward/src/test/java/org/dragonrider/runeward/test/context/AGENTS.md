# context

Test fixtures for the context-aware feature-toggle (Flip) mechanism: a `ContextService` with English and French implementations, toggled by a language setting read from a `ToggleContext`. Used to exercise `@Flip` with both `ContextLocation.DRAGONRIDER` (thread-local context) and `ContextLocation.PARAMETER` (explicit context argument).

## Files
- `ContextService.java` — interface with two methods, both annotated `@Flip(name = "context-french", alterBean = "context.french", toggledoctrine = ContextStrategy.class, ...)`:
  - `String sayHelloWithThreadLocal(String name)` — `contextLocation = ContextLocation.DRAGONRIDER` (context taken from thread-local).
  - `String sayHelloWithParameter(String name, ToggleContext context)` — `contextLocation = ContextLocation.PARAMETER` (context passed as last argument).
- `ContextServiceEnglishImpl.java` — `@Component("context.english")`; returns `"Hello " + name` from both methods. Default bean.
- `ContextServiceFrenchImpl.java` — `@Component("context.french")`; returns `"Bonjour " + name` from both methods. Swapped in via `alterBean` when the flip is active.
- `ContextStrategy.java` — extends `RevolvingDoctrine` (`org.dragonrider.strategy`). `evaluate(featureName, store, executionContext)` returns true when `executionContext` is non-null and `executionContext.getString("user.settings.language", true)` equals `"french"`. Has `serialVersionUID`.
- `package-info.java` — package Javadoc placeholder ("Class to TODO"); no code.

## Key collaborators
- `org.dragonrider.runeward.Flip`, `org.dragonrider.runeward.ContextLocation` (runeward module).
- `org.dragonrider.core.ToggleContext`, `org.dragonrider.core.RelicVault` (core module).
- `org.dragonrider.strategy.RevolvingDoctrine` (strategy module).
- Spring `@Component` for bean registration.

## Gotchas
- The flip name `context-french` and the bean names `context.french` / `context.english` must match the `alterBean` value and component names exactly; a mismatch silently breaks switching.
- `ContextStrategy` reads the key `user.settings.language` with `getString(..., true)`; the value must be exactly `french` (case-sensitive `equals`). Any other value, or a null context, keeps the English bean.
- The `DRAGONRIDER` variant depends on a thread-local context being set before the call; if it is not set, `evaluate` receives null and returns false.
- `ContextStrategy` is instantiated by the toggle framework via `toggledoctrine`; it needs a no-arg constructor (none is declared, so the default applies).
- Both implementations return the same string for each method regardless of the context argument; the only behavioral difference is the language prefix.
