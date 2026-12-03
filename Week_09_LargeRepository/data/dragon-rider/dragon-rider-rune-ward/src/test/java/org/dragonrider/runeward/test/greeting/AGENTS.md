# greeting

Test fixtures for the `@Flip`-based language toggle feature: a `GreetingService` interface with English and French Spring components, and a JUnit test that verifies the toggles. Package: `org.dragonrider.runeward.test.greeting`.

## Files

- `GreetingService.java`: Interface with two methods, each annotated `@Flip(name = "language-french", ...)`.
  - `sayHello(String name)`: `@Flip` with `alterBean = "greeting.french"` (swaps to the bean named `greeting.french`).
  - `sayHelloWithClass(String name)`: `@Flip` with `alterClazz = GreetingServiceFrenchImpl.class`.
- `GreetingServiceEnglishImpl.java`: `@Component("greeting.english")`. `sayHello` returns `"Hello " + name`; `sayHelloWithClass` returns `"Hi " + name`.
- `GreetingServiceFrenchImpl.java`: `@Component("greeting.french")`. `sayHello` returns `"Bonjour " + name`; `sayHelloWithClass` returns `"Salut " + name`.
- `GreetingServiceTest.java`: JUnit 4 test using `@RunWith(SpringJUnit4ClassRunner.class)` and `@ContextConfiguration("classpath:applicationContext-dragonrider-runeward-test.xml")`.
  - Autowires `DragonRider`, `greeting.english` `GreetingService`, and `context.english` `ContextService` (from `org.dragonrider.runeward.test.context`).
  - `testRUNEWARD`: checks the English greeting, enables `language-french`, then checks the French greeting.
  - `testRUNEWARDWithParameter` and `testRUNEWARDWithThreadLocal`: enable `context-french` and set `user.settings.language` in a `ToggleContext`.
  - `@After disable()`: disables `language-french`.
- `package-info.java`: Package Javadoc placeholder ("Class to TODO"), with no code.

## Gotchas

- Flip behavior depends on the Spring context and the `DragonRider` toggle state. Tests change global toggles, so `@After` must reset them. Only `language-french` is reset there. `context-french` is enabled in two tests and never disabled, so test order can affect results.
- `GreetingServiceTest` requires the `applicationContext-dragonrider-runeward-test.xml` file on the classpath. The beans `greeting.english`, `greeting.french`, and `context.english` must be defined through component scanning or XML.
- `sayHelloWithClass` uses `alterClazz` with a concrete class, not a bean name. The test does not exercise this method.
- `testRUNEWARDWithThreadLocal` uses `dragonrider.getCurrentContext()`, which means the context is tied to the current thread.
