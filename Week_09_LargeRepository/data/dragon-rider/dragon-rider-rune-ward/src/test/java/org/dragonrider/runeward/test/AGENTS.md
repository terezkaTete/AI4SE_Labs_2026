# test

Root of the runeward module's test sources (`org.dragonrider.runeward.test`). It holds no classes itself; each subfolder contains a self-contained `@Flip` fixture set or test, and all of them share the same DragonRider toggle state.

## Files

No files directly in this folder. Look in the subfolders below.

## Subfolders

- `context/`: `ContextService` with English and French beans, a `ContextStrategy` that reads `user.settings.language` from a `ToggleContext`. Look here for thread-local (`DRAGONRIDER`) and parameter (`PARAMETER`) context flips.
- `exception/`: `ApplicationException`, an unchecked test-only exception with a single no-arg constructor. Look here when a test needs to throw a known error.
- `goodbye/`: `GoodbyeService` with English and French implementations and six `@Flip` methods, including exception-throwing variants. Look here for `alterBean` vs `alterClazz` tests and exception-path tests.
- `greeting/`: `GreetingService` with English and French components and `GreetingServiceTest`, which toggles `language-french` and `context-french`. Look here for the basic language-toggle example.
- `limit/`: `InvalidParameter`, a `@Ignore`d JUnit test that drives `FeatureAdvisor.invoke` with a fake `MethodInvocation`. Look here for `FeatureAdvisor` invocation experiments; it does not run by default.
- `noalterbean/`: `SampleService` with `@Flip(name = "AwesomeFeature")` and a plain implementation, plus a test that creates and disables the feature. Look here for a feature gate that returns `null` when disabled.
- `noannotation/`: `GreetingService2` and three language implementations wired via XML (`applicationContext-no-annotation.xml`), with tests for French and German flips. Look here when beans are configured in XML rather than by annotation.
- `service/`: paired `@Service` and `@Repository` English/French fixtures for `language-french`, each with its own test. Look here for layer-specific flip tests.
- `wholeclass/`: `WholeClassFlipping` with English and French `@Component`s and a test for whole-bean swapping. Look here for the simplest `alterBean` example.

## Gotchas

- Every test here uses `applicationContext-dragonrider-runeward-test.xml` or `applicationContext-no-annotation.xml` on the test classpath. Those XML files are not in this tree. Without them, Spring tests fail to start.
- DragonRider feature state is global across the whole Spring context. The same flip names appear in several subfolders (`language-french` in `greeting`, `service`, `wholeclass`, and `noannotation`), so a test that leaves a flag enabled can change results in another package.
- `@After` cleanup is not uniform. `greeting` leaves `context-french` enabled, and `noalterbean` never resets `AwesomeFeature`. Check each test's cleanup before adding tests that depend on those flags.
- `goodbye` uses `language-english`, while the other fixtures use `language-french`. Its French implementation has no `@Flip` target.
- Nothing in this tree is production code. It is in `src/test/java`, so it is not on the main runtime classpath. Keep production logic out of it.
- Beans are identified by string names (`whole.english.service`, `greeting.french`, and so on). These must match the `@Flip` `alterBean` values and the XML context exactly.
