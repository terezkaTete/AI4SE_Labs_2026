# thymeleaf

Thymeleaf integration for the DragonRider web layer: a message resolver that serves i18n text from classpath properties files, and a dialect with two attribute processors that show or hide elements based on DragonRider feature checks.

## Files

- **CustomMessageResolver.java**: `IMessageResolver` implementation (`name` `customMessageResolver`, `getOrder()` returns `0`). Public no-arg constructor.
  - `initialize()`: loads `dragonrider-messages.properties` (UTF-8) from the classpath into `defaultMessages`. The constructor does not call it.
  - `resolveMessage(ITemplateContext, Class, String, Object[])`: looks up the key in the locale's bundle, falling back to the default bundle. Applies `MessageFormat` when args are given. A missing key returns `<span style="color:red">{key} not found</span>`.
  - `createAbsentMessageRepresentation(...)`: returns `String.format("<{}: NOT STRING FOUND>", s)`. `{}` is not a format specifier, so the output is literally `<{}: NOT STRING FOUND>`.
  - Locale bundles are `dragonrider-messages_<language>.properties`. Only `locale.getLanguage()` is used, never the country.
- **DRAGONRIDERDialect.java**: `AbstractDialect` subclass. Constructor `DRAGONRIDERDialect(String name)`. It registers no processors in this file.
- **DragonRiderEnableAttrProcessor.java**: extends `AbstractStandardConditionalVisibilityTagProcessor`. `isVisible` reads the attribute value as a feature name and returns `DragonRider.check(feature)`.
- **DragonRiderDisableAttrProcessor.java**: same structure, returning `!DragonRider.check(feature)`.
- Both processors return `false` for a null or blank feature value. Their constructors are `protected` with signature `(TemplateMode, String dialectPrefix, String attrName, int precedence)`.
- Both processors depend on `org.dragonrider.DragonRider` (defined outside this folder) and on `org.dragonrider.web.bean.WebConstants` for the UTF-8 encoding constant.

## Gotchas

- **Message bundles are cached per language.** `resolveProperties` caches each language on first use. A missing language file is cached as `null`, so that language falls back to the defaults until restart.
- **Thread safety.** The `messages` map is a plain `HashMap` filled lazily inside `resolveProperties` with no synchronization. Concurrent first requests for a locale can race.
- **Call `initialize()`.** Without it, `defaultMessages` stays empty and default lookups fail.
- **Fresh `DragonRider` per check.** Each `isVisible` call creates `new DragonRider()`. The commented-out `getDragonRider(arguments.getContext())` shows an earlier design that took it from the context.
- **Dialect is empty.** `DRAGONRIDERDialect` does not register the two attribute processors, so they are inactive unless something else adds them.
- **`createAbsentMessageRepresentation` is broken.** Use `%s` if this path is ever fixed. Do not rely on its current output.
