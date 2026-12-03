# goodbye

Test fixtures for the `@Flip` feature: a `GoodbyeService` interface with English and French implementations, used to exercise bean and class-based alteration of annotated methods in `dragonrider-runeward`. The package also includes a deliberately throwing English variant path via `ApplicationException` and `InvocationTargetException`.

## Files

- `GoodbyeService.java` - Interface declaring six methods, each annotated `@Flip(name = "language-english", ...)`. Methods are `sayGoodbye(String)`, `sayGoodbyeWithClass(String)`, `sayGoodbyeThrowException()`, `sayGoodbyeWithClassThrowException()`, `sayGoodbyeInvocationTargetExceptionNull()`, and `sayGoodbyeWithClassInvocationTargetExceptionNull()`. Methods with the `WithClass` suffix use `alterClazz = GoodbyeServiceEnglishImpl.class`; the others use `alterBean = "goodbye.english"`.
- `GoodbyeServiceEnglishImpl.java` - `@Component("goodbye.english")` implementation. `sayGoodbye` returns `"Goodbye " + name`; `sayGoodbyeWithClass` returns `"See you " + name`. The void `...ThrowException` methods throw `ApplicationException`. The `...InvocationTargetExceptionNull` methods throw `new InvocationTargetException(null)`.
- `GoodbyeServiceFrenchImpl.java` - `@Component("goodbye.french")` implementation with the same method set. Returns `"Au revoir " + name` and `"A plus " + name`, and throws the same exceptions. It is not referenced by any `@Flip` annotation in this folder.
- `package-info.java` - Empty package Javadoc (placeholder "Class to TODO") plus the license header.

## Dependencies

- `org.dragonrider.runeward.Flip` (annotation, main source of the module).
- `org.dragonrider.runeward.test.exception.ApplicationException` (thrown by implementations).
- Spring `@Component` for bean registration by name.

## Gotchas

- `alterBean` values must match the `@Component` names (`goodbye.english`). Renaming either side breaks the flip silently or at runtime.
- `alterClazz` references `GoodbyeServiceEnglishImpl` directly, so the English class must remain on the classpath, and it is instantiated through that class rather than the Spring context.
- The French implementation is a bean but has no `@Flip` target pointing to it. Adding one requires a new `@Flip` value or a flip configuration for `language-english`.
- `InvocationTargetException(null)` is intentional: tests check handling of a null target.
- Do not add production logic here; this is test code.
