# noalterbean

Sample package showing how a Spring service method gated by a DragonRider feature toggle (`@Flip`) is implemented and tested. Use it as a reference for feature-flag wiring, or as a template for similar tests.

## Files
- `SampleService.java`: interface. `String someAwesomeFeature(String param1)` is annotated `@Flip(name = "AwesomeFeature")`, so calls are gated by that feature.
- `SampleServiceFeature.java`: `@Component("dragonrider.runeward.noalterbean")` implementation of `SampleService`. `someAwesomeFeature` returns `param1` unchanged. It has no feature check of its own.
- `SampleServiceFeatureTest.java`: JUnit 4 test run with `@RunWith(SpringJUnit4ClassRunner.class)` and `@ContextConfiguration("classpath:applicationContext-dragonrider-runeward-test.xml")`. It autowires `DragonRider dragonrider` (from `org.dragonrider`) and `SampleService sample`, and uses `org.dragonrider.test.AssertDragonRider` for assertions.
  - Calls `dragonrider.createFeature("AwesomeFeature", true)`, then checks that the feature exists and is enabled.
  - Expects `"HELLO"` back from `sample.someAwesomeFeature("HELLO")` while enabled.
  - Calls `dragonrider.disable("AwesomeFeature")` and expects `null` from the same call.

## Gotchas
- The feature gating is not in these files. The `null` result when disabled comes from the `@Flip` annotation, which must be processed by the Spring context defined in `applicationContext-dragonrider-runeward-test.xml`. That XML is not in this folder. If the test fails with a non-null result when disabled, check that configuration first.
- `SampleServiceFeature` never returns `null` itself. Any `null` result comes from the feature gate.
- The feature name in `@Flip(name = ...)` must match the name passed to `createFeature` and `disable` (`"AwesomeFeature"`).
- The service is injected by its interface (`SampleService`), not by the bean name `dragonrider.runeward.noalterbean`. Keep the interface type in injection points so the gated proxy is used.
- The test changes shared DragonRider feature state and does not reset it afterwards. Other tests in the same Spring context may see `AwesomeFeature` enabled or disabled.

## Subfolders
- None.
