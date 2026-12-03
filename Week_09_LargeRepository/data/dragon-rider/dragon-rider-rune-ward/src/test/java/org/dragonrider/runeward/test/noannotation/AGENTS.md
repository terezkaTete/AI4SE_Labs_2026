# noannotation

Test fixtures for the `@Flip` feature in `dragonrider-runeward`, exercising Flip-annotated interface methods and implementations without Spring annotations (wiring is done in `applicationContext-no-annotation.xml`). Contains a `GreetingService2` interface, three language implementations, and a JUnit/Spring test that toggles features and checks which implementation answers.

## Files

- `GreetingService2.java`: interface with three methods, each annotated `@Flip`:
  - `sayHello(String)` - `@Flip(name = "language-french", alterBean = "greeting.noannotation.french")`, switches to a bean by name.
  - `sayHelloWithClass(String)` - `@Flip(name = "language-french", alterClazz = GreetingServiceFrenchImpl2.class)`, switches by class.
  - `sayHallow(String)` - `@Flip(name = "language-german", alterClazz = GreetingServiceGermanImpl.class)`.
- `GreetingServiceEnglishImpl2.java`: default implementation. Returns "Hello", "Hi". `sayGerman()` is annotated `@Flip(name = "language-french", alterClazz = GreetingServiceGermanImpl.class)`, and `sayHallow` delegates to it.
- `GreetingServiceFrenchImpl2.java`: French implementation. Returns "Bonjour" and "Salut"; `sayHallow` delegates to `sayHelloWithClass`.
- `GreetingServiceGermanImpl.java`: German implementation. Returns "Guten Tag" and "Hallo"; `sayHallow` delegates to `sayHelloWithClass`.
- `RuneWardWithoutAnnotationTest.java`: Spring JUnit4 test (`SpringJUnit4ClassRunner`, `@ContextConfiguration("classpath:applicationContext-no-annotation.xml")`). Autowires `org.dragonrider.DragonRider` and the bean `greeting.noannotation.english` (`@Qualifier`). Calls `enable`/`disable` with `language-french` and `language-german` and asserts the returned greeting prefix.

## Gotchas

- Beans and Flip configuration come from XML (`applicationContext-no-annotation.xml`, on the classpath), not from annotations on the classes; the `@Flip` annotations on the interface and implementations are the only Flip metadata in this folder.
- `alterBean` refers to a bean name (`greeting.noannotation.french`); `alterClazz` refers to a class. The two forms are used interchangeably in the interface.
- The test expects the feature flags to start disabled; each test toggles them and `testRUNEWARD` ends with `language-french` disabled.
- Flags are shared across tests in the same Spring context, so test order can matter if one test leaves a flag enabled.
- `GreetingServiceEnglishImpl2.sayGerman()` is annotated with a `language-french` flip pointing to the German class, which is not what its name suggests; check this before relying on it.
- No thread-safety guarantees are stated in these files.
