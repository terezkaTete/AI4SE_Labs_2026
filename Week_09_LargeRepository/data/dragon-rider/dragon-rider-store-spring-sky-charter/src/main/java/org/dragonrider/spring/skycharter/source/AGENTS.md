# source

Bridge that exposes a DragonRider property store as a Spring Cloud Config property source during bootstrap. Contains the Spring Boot auto-configuration, the `PropertySource`/`PropertySourceLocator` implementations, and the package documentation.

## Files

- **DragonRiderBootstrapConfiguration.java**: `@Configuration` entry point. Nested `protected static class DragonRiderPropertySourceConfiguration` is `@Configuration`, `@EnableConfigurationProperties`, and `@ConditionalOnProperty(name = "spring.cloud.custom.config.enabled", matchIfMissing = true)`. Its constructor takes a `DragonRider` bean (constructor injection) and prints it to stdout. The `@Bean` method `customPropertySourceLocator()` returns a `DragonRiderPropertySourceLocator`.
- **DragonRiderPropertySourceLocator.java**: `implements PropertySourceLocator` (Spring Cloud Bootstrap). Constructor `DragonRiderPropertySourceLocator(DragonRider)`. `locate(Environment)` returns a new `DragonRiderPropertySource` on every call.
- **DragonRiderPropertySource.java**: `extends EnumerablePropertySource<Map<String, Property<?>>>`. Public constructor `DragonRiderPropertySource(DragonRider)` uses the name `"DRAGONRIDERSource"`. A protected constructor `(String name)` exists for subclasses. `getPropertyNames()` returns all names from `getPropertiesStore().listPropertyNames()`. `getProperty(String)` returns `null` if `existProperty` is false, otherwise the `Property<?>` from `readProperty`.
- **package-info.java**: Package Javadoc only ("Use DragonRider as data source for Spring Cloud Config").

## Dependencies

- `org.dragonrider.DragonRider` (core API, supplies `getPropertiesStore()`)
- `org.dragonrider.property.Property` (values returned by the property source)
- Spring Boot autoconfigure, Spring Cloud Config and Bootstrap (`PropertySource`, `PropertySourceLocator`)

## Gotchas

- Auto-configuration requires a `DragonRider` bean in the context. Without one, the nested configuration cannot be constructed.
- The `spring.cloud.custom.config.enabled` property is treated as enabled when missing (`matchIfMissing = true`). Set it to `false` to disable the locator.
- `DragonRiderPropertySource` returns `Property<?>` objects, not plain strings, from `getProperty`. Callers expecting `String` values will need conversion.
- `DragonRiderPropertySource` keeps a reference to `DragonRider` and calls the store on every access. No caching is done here.
- The bootstrap configuration prints the `DragonRider` instance to `System.out` in its constructor.
- The `DragonRider` field in the nested configuration is not `final`. The locator is built once in the `@Bean` method.
- The protected `DragonRiderPropertySource(String)` constructor leaves `dragonrider` null. Subclasses must set it, or every method will throw `NullPointerException`.
- Thread safety is not addressed in these files. Thread safety depends on the `DragonRider` store implementation.
