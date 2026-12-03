# placeholder

Test folder for the placeholder-resolution feature of the `dragonrider-runeward` module. It contains a Spring-driven JUnit 4 test and the sample beans and property types it injects, using the context `applicationContext-dragonrider-placeholder.xml`.

## Files

- `PlaceHolderTest.java`: JUnit 4 test run by `SpringJUnit4ClassRunner` with `@ContextConfiguration("classpath:applicationContext-dragonrider-placeholder.xml")`. Autowires `DragonRider` and `SampleBean`, and checks that `getPropertiesStore()` and `getRelicVault()` are non-null. Fields annotated with `@DRAGONRIDERProperty` and `@DRAGONRIDERFeature` are asserted in `testPlaceHolderWithAnnotation()`.
- `PropertyExotic.java`: `Property<String>` subclass with no-arg and `(String name, String mm)` constructors, a `m` field with `getM()`/`setM()`, and `fromString(String)`, which returns `v.toUpperCase()`.
- `SampleBean.java`: plain POJO with `int p` (`getP()`/`setP(int)`) and `boolean f` (`isF()`/`setF(boolean)`). It is populated by the Spring context XML, not by annotations.

## Annotations used in the test

- `@DRAGONRIDERProperty("name")`: injects a property by name. Targets `PropertyInt` (`pro`), `Integer` (`pro2`), and primitive `int` (`pro3`). `value = "toto", required = false` leaves the field `null` when the property is missing (`pro4`). `"pExo"` injects a `PropertyExotic` (`exo`).
- `@DRAGONRIDERFeature("AwesomeFeature")`: injects a feature as `Feature`, `Boolean`, or `boolean`. `required = false` with `"i-dont-exist"` leaves the field `null`.

## Dependencies

- `org.dragonrider.DragonRider`: provides `getPropertiesStore()` and `getRelicVault()`.
- `org.dragonrider.core.Feature`, `org.dragonrider.property.PropertyInt`, `org.dragonrider.property.Property`.
- `org.dragonrider.spring.autowire.DRAGONRIDERProperty` and `DRAGONRIDERFeature`.
- The Spring context file `applicationContext-dragonrider-placeholder.xml` must be on the test classpath (under `src/test/resources`). It defines the beans and the `pInt`, `toto`, `pExo`, and `AwesomeFeature` values the test expects. The file is not in this folder, so check the module's test resources when changing these tests.

## Gotchas

- Injection happens through Spring, so field values are set only when the test context loads. The `= null` and `= false` initializers are overwritten.
- `pInt` is expected to resolve to `1`, and `AwesomeFeature` to be enabled. Changing the XML context changes these assertions.
- `PropertyExotic.fromString` uppercases its input, so the value stored for `pExo` is uppercase.
- Because `required = false` is used, a missing `toto` or `i-dont-exist` yields `null` instead of failing the context.
