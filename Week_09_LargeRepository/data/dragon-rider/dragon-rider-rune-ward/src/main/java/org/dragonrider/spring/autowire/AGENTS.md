# autowire

Spring `BeanPostProcessor` that injects DragonRider properties and features into fields of Spring-managed beans. Fields are annotated with `@DRAGONRIDERProperty` or `@DRAGONRIDERFeature`, and injection runs after bean initialization.

## Files

- `AutowiredDRAGONRIDERBeanPostProcessor.java`: `@Component("dragonrider.autowiringpostprocessor")` implementing `BeanPostProcessor`.
  - Autowires a `DragonRider` field (`dragonrider`) used to look up properties and features.
  - `postProcessBeforeInitialization(Object, String)`: returns the bean unchanged.
  - `postProcessAfterInitialization(Object, String)`: returns `null` for a null bean. Otherwise it scans all fields of the class hierarchy (up to `Object`). A field with `@DRAGONRIDERProperty` goes to `autoWiredProperty`. A field with `@DRAGONRIDERFeature` goes to `autoWiredFeature`.
  - Name resolution: the annotation `value()` is used if non-empty, otherwise the field name.
  - `autoWiredFeature`: a `Feature` field receives the `Feature`. A `Boolean` or `boolean` field receives `feature.isEnable()`. Any other type throws `IllegalArgumentException`. Injection is skipped when the feature is null.
  - `autoWiredProperty`: a `Property` field receives the `Property`. Otherwise, if the property's `parameterizedType()` is assignable to the field type, the field receives `property.getValue()`. `Integer` to `int`, `Long` to `long`, and `Double` to `double` are also handled through boxing, with a null-value check.
  - `readProperty` and `readFeature` do the lookup and are called with the `required` flag. `injectValue` does the field write. Neither is shown in this file.
- `DRAGONRIDERProperty.java`: runtime annotation for fields, methods, parameters, and annotation types. Attributes: `String value()` (required) and `boolean required() default true`.
- `DRAGONRIDERFeature.java`: runtime annotation with the same targets and attributes as `DRAGONRIDERProperty`.
- `package-info.java`: package Javadoc describing the package as providing injection of control and autowiring through dedicated annotations.

## Gotchas

- Injection happens only in `postProcessAfterInitialization`. Beans created outside the Spring container are not processed.
- The processor must be picked up by the Spring context. It is a `@Component`, so the `org.dragonrider.spring.autowire` package must be included in component scanning.
- The `DragonRider` field is `@Autowired`, so a `DragonRider` bean must exist in the context.
- Only fields are processed. `@DRAGONRIDERProperty` and `@DRAGONRIDERFeature` allow `METHOD` and `PARAMETER` targets, but this processor ignores them.
- Superclass fields are scanned too, including private ones.
- Feature fields must be `Feature`, `Boolean`, or `boolean`. Any other type fails with `IllegalArgumentException` at startup.
- With `required = false`, a missing property or feature leaves the field untouched, since injection is skipped when the lookup returns null.
- For property injection, an `int`, `long`, or `double` field needs a matching property with a non-null value. Otherwise the value is not injected.
