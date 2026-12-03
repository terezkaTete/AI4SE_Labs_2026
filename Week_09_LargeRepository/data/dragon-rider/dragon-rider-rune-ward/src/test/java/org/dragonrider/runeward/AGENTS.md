# runeward

Test sources for the `org.dragonrider.runeward` package in the dragonrider-runeward module. The two JUnit 4 classes here are Spring-backed integration tests for `@Flip` feature switching and `DragonRider` feature toggles. The `cglib`, `tag`, and `test` subfolders hold the rest of the package.

## Files

- `FeatureAdvisorTest.java`: `@RunWith(SpringJUnit4ClassRunner.class)` with `@ContextConfiguration("classpath:applicationContext-dragonrider-runeward-test.xml")`. Autowires `DragonRider`, `GreetingService` (`@Qualifier("greeting.english")`), and `GoodbyeService` (`@Qualifier("goodbye.french")`).
  - `@Before createFeatures()` creates `language-english` and `language-french` if missing. `@After disableFeatures()` disables both.
  - Active tests: `testAnnotatedFlippingwithalterBean`, `testAnnotatedFlippingifqualifiedimplementationisnotthefirstclassqualifiednameinnaturalordering`, `testNamespace`, and two tests expecting `IllegalArgumentException` (`testAlterBeanInvokeThrowInvocationTargetExceptionNull`, `testAlterClazzInvokeThrowInvocationTargetExceptionNull`).
  - `@Ignore`d: `testAnnotatedFlippingwithalterClazz` and the `...alterClazz...ifqualified...` test.
  - `testNamespace` calls the private no-arg constructor of `DragonRiderNameSpaceConstants` through `setAccessible(true)`.
- `FeatureAdvisorBisTest.java`: a `@Ignore`d experiment. It declares `InvalidService1` with `@Flip(name = "name")` on `foo(String)`, plus a nested `ContextConfiguration` class (its `@Configuration` is commented out) containing a `@Component` `InvalidServiceImpl`. `testInvalid()` expects `IllegalArgumentException` but only prints `OK`, and it never runs.

## Subfolders

- `cglib/`: CGLIB proxy-mode variant (`Aspect`, `AspectConfiguration`, `FeatureAdvisorCGLIBTest` with `@ActiveProfiles("cglib")`). Look here for proxy-mode tests.
- `tag/`: tests for `AutowiredDRAGONRIDERBeanPostProcessor` and the `springctx-dragonridergonridertags-{1,2,3}.xml` contexts. Look here for post-processor tests.
- `test/`: root of the `org.dragonrider.runeward.test` fixtures (`greeting`, `goodbye`, `service`, and others). Look here for the `@Flip` services these tests autowire.

## Dependencies

- `org.dragonrider.DragonRider`: `exist`, `createFeature`, `enable`, `disable`.
- `org.dragonrider.spring.namespace.DragonRiderNameSpaceConstants`.
- `org.dragonrider.runeward.test.greeting.GreetingService` and `org.dragonrider.runeward.test.goodbye.GoodbyeService`, which live under `test/`.
- `applicationContext-dragonrider-runeward-test.xml`: must be on the test classpath. It is not in this folder.

## Gotchas

- The Spring context XML is loaded from the classpath. If it is missing, the context fails to start before any test runs.
- Both tests toggle `language-english` and `language-french`. Cleanup happens only in `@After`, so a failing test must not leave these flags in a state that other tests depend on.
- `FeatureAdvisorTest` sets no `@ActiveProfiles`, unlike `cglib/FeatureAdvisorCGLIBTest`, so this class does not activate the `cglib` profile.
- Three tests are `@Ignore`d and do not run: the two `alterClazz` tests in `FeatureAdvisorTest` and `FeatureAdvisorBisTest.testInvalid`.
- Nothing in `FeatureAdvisorBisTest` is wired into a Spring context by this file, and its `testInvalid` makes no assertion.
