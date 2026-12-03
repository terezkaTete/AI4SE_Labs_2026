# cglib

This folder holds the test setup for the CGLIB proxy mode of the runeward feature-flipping tests. It contains a pass-through Spring AOP aspect, a configuration that enables it under the `cglib` profile, and a JUnit 4 integration test that checks language-based service switching.

## Files

- `Aspect.java`: `@Component` and `@Aspect` class with one `@Around("execution(* org.dragonrider..*.*(..))")` advice, `aroundRestService(ProceedingJoinPoint)`, which only calls `proceed()`. It adds no behavior of its own.
- `AspectConfiguration.java`: `@Configuration`, `@Profile("cglib")`, and `@EnableAspectJAutoProxy(proxyTargetClass = true)`. It activates AspectJ auto-proxying with CGLIB class proxies only when the `cglib` profile is active.
- `FeatureAdvisorCGLIBTest.java`: JUnit 4 test run with `SpringJUnit4ClassRunner`, `@ActiveProfiles("cglib")`, and `@ContextConfiguration("classpath:applicationContext-dragonrider-runeward-test.xml")`. It autowires `DragonRider` and the beans qualified `greeting.english`, `goodbye.french`, and `whole.english`.
  - Feature names used: `language-english`, `language-french`.
  - `@Before createFeatures()` creates both features if missing. `@After disableFeatures()` disables both.
  - `testAnnotatedFlippingwithalterBean` and `testAnnotatedFlippingifqualified...` check that toggling a feature switches the returned greeting or goodbye.
  - `testWholeClassFlipping` checks that all methods of `WholeClassFlipping` switch together.
  - `testAlterBeanInvokeThrowInvocationTargetExceptionNull` and `testAlterClazzInvokeThrowInvocationTargetExceptionNull` expect `IllegalArgumentException`.
  - `testNamespace` reflectively instantiates `DragonRiderNameSpaceConstants`.
  - `testAnnotatedFlippingwithalterClazz`, `...alterClazzifqualified...`, and the test named `testAnnotatedFlippingwithalterClazz...` are `@Ignore`d.

## Dependencies

- `org.dragonrider.DragonRider`: feature API used by the test (`exist`, `createFeature`, `enable`, `disable`).
- `org.dragonrider.runeward.test.*` (`greeting`, `goodbye`, `wholeclass`): test services and their implementations. Not in this folder.
- `org.dragonrider.spring.namespace.DragonRiderNameSpaceConstants`: namespace constants class.
- `applicationContext-dragonrider-runeward-test.xml`: test Spring context on the classpath. Not in this folder.

## Gotchas

- The aspect does not switch implementations. It only proceeds to the target. Feature-based switching must come from elsewhere in the code base, and this folder's tests verify its results.
- The pointcut matches every method execution under `org.dragonrider..`. Because `proxyTargetClass = true`, matched beans are proxied by CGLIB subclasses, so final classes and final methods cannot be intercepted.
- The `cglib` profile must be active. Without it, `AspectConfiguration` is not loaded and the test context lacks these proxies.
- Tests share feature state. Each test depends on `@Before` creating the features and `@After` disabling them, so a test that changes a flag in the middle of execution must not rely on prior state.
