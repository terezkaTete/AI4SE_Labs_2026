# limit

This folder holds a single JUnit 4 test class, `InvalidParameter`, which exercises `FeatureAdvisor` with a `@Flip` annotated method. The test is disabled with `@Ignore`, so it does not run in a normal build.

## Files

- `InvalidParameter.java`: `@Ignore` JUnit test class (package `org.dragonrider.runeward.test.limit`).
  - Nested types: `interface IDoIt` with `@Flip(name = "f1") void doIt(String a)`, plus non-static inner classes `IDoItImpl` and `IDoItImpl2` that implement it. `IDoItImpl2` is unused.
  - `testInvalidParameter()` is annotated `@Test(expected = IllegalArgumentException.class)`. It calls `doIt("")` directly, creates `new FeatureAdvisor()`, and calls `setDragonRider(new DragonRider("test-dragonrider-features.xml"))`.
  - It then builds an anonymous `org.aopalliance.intercept.MethodInvocation` whose `getThis()` returns the service, and whose `getMethod()` returns `IDoIt.doIt(String)` via reflection. It passes this to `FeatureAdvisor.invoke(mi)`.
  - Collaborators: `org.dragonrider.DragonRider` and `org.dragonrider.runeward.FeatureAdvisor` (module `dragonrider-runeward`), and `org.dragonrider.runeward.Flip`.

## Gotchas

- The class and test are both `@Ignore`d. Remove `@Ignore` to run it, and expect the test to be evaluated only if the assertion holds.
- The test depends on the classpath resource `test-dragonrider-features.xml`, which is not in this folder. `DragonRider` must be able to load it.
- `getArguments()` returns `null` in the fake `MethodInvocation`, and `proceed()` returns `null`. Any `FeatureAdvisor` logic that reads arguments will see `null`.
- The `@Flip` feature name is `"f1"`. The test's pass or fail depends on the feature configuration in the XML resource.
- `IDoItImpl` and `IDoItImpl2` are non-static inner classes, so they need an enclosing instance if instantiated outside this class.
