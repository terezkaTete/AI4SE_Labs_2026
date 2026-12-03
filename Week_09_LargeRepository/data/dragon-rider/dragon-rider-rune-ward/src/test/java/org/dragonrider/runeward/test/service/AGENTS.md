# service

Test fixtures for the `@Flip` feature: paired English/French implementations of a simple service and repository interface, plus Spring-based JUnit tests that toggle the `language-french` flip and check the results. Package: `org.dragonrider.runeward.test.service`.

## Files
- `FlippingServiceStereotype.java` - Interface with `String hello1()` and `String hello2()`. Annotated `@Flip(name="language-french", alterBean="whole.french.service")`. The flip swaps the bean to the French alternative when enabled.
- `FlippingServiceEnglish.java` - `@Service("whole.english.service")`. Returns `"Hello"` and `"Big Ben"`.
- `FlippingServiceFrench.java` - `@Service("whole.french.service")`. Returns `"Francais"` and `"Tour eiffel"`.
- `FlippingServiceTest.java` - Spring JUnit4 test (`SpringJUnit4ClassRunner`, `@ContextConfiguration("classpath:applicationContext-dragonrider-runeward-test.xml")`). Autowires `DragonRider dragonrider` and the `whole.english.service` bean, asserts English output, calls `dragonrider.enable("language-french")`, asserts French output. `@After` calls `dragonrider.disable("language-french")`.
- `FlippingRepositoryStereotype.java` - Repository-layer twin of the service interface. Annotated `@Flip(name="language-french", alterBean="whole.french.repo")`.
- `FlippingRepositoryEnglish.java` - `@Repository("whole.english.repo")`. Same strings as the service English class.
- `FlippingRepositoryFrench.java` - `@Repository("whole.french.repo")`. Same strings as the service French class.
- `FlippingRepositoryTest.java` - Same structure as `FlippingServiceTest`, targeting `whole.english.repo`.
- `package-info.java` - Javadoc placeholder with a TODO; no code.

## Gotchas
- Beans are discovered through component scanning and identified by qualifier name (`whole.english.*`, `whole.french.*`). Tests inject by `@Qualifier`, so the names must match the `@Flip(alterBean=...)` values exactly.
- The flip is toggled at runtime through the `DragonRider` bean, not by configuration. Tests depend on the Spring context in `applicationContext-dragonrider-runeward-test.xml` being present on the test classpath (it is not in this folder).
- `@After` disables `language-french` so that state does not leak between tests. Any new test in this folder must do the same, or it will see French output.
- The English and French classes do not share a base class. Each interface method is repeated and must be kept in sync by hand.
- The `@Flip` annotation (`org.dragonrider.runeward.Flip`) is defined outside this folder.
