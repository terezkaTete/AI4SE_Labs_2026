# wholeclass

Test fixtures for whole-class flipping (`@Flip`) in the RuneWard test suite. The classes here show a Flip-annotated interface with English and French `@Component` implementations, and a Spring test that toggles the `language-french` flip and checks which bean responds.

## Files
- `WholeClassFlipping.java` - Interface annotated `@Flip(name="language-french", alterBean="whole.french")`. Declares `String hello1()` and `String hello2()`. The `alterBean` value names the bean that replaces the default when the flip is enabled.
- `WholeClassFlippingEnglish.java` - `@Component("whole.english")` implementation. `hello1()` returns `"Hello"`, `hello2()` returns `"Big Ben"`. This is the default behavior.
- `WholeClassFlippingFrench.java` - `@Component("whole.french")` implementation. `hello1()` returns `"Francais"`, `hello2()` returns `"Tour eiffel"`. Used as the altered bean when `language-french` is enabled.
- `WholeClassFlippingTest.java` - JUnit 4 test run with `SpringJUnit4ClassRunner`, configured by `@ContextConfiguration("classpath:applicationContext-dragonrider-runeward-test.xml")`. Autowires `DragonRider dragonrider` and the `whole.english` bean via `@Qualifier`. `testRUNEWARDClass()` checks English output, calls `dragonrider.enable("language-french")`, then checks French output. An `@After disable()` method calls `dragonrider.disable("language-french")`.
- `package-info.java` - Package Javadoc placeholder ("Class to TODO"). No code.

## Related classes and modules
- `org.dragonrider.runeward.Flip` - the annotation used on the interface (`name`, `alterBean`).
- `org.dragonrider.DragonRider` - the runtime entry point the test uses to enable and disable flips by name.
- `applicationContext-dragonrider-runeward-test.xml` - Spring context on the test classpath; must define the flip wiring and component scanning for these beans.

## Gotchas
- The test injects the English bean by qualifier, so the flip is expected to swap behavior on that same injected reference. Do not inject the French bean directly in tests for this flip.
- The test state is global. `@After` disables `language-french`, so a failing assertion before cleanup still resets it. Keep that cleanup if you add tests.
- The flip name (`language-french`) appears in the annotation, the test enable/disable calls, and must match exactly. The `alterBean` value (`whole.french`) must match the French `@Component` name.
- Bean names are string literals in `@Component` and `@Qualifier`. Renaming one requires updating all of them plus the XML context.
- Assertions use `startsWith`, so output may be extended without breaking the test.

## Subfolders
(none)
