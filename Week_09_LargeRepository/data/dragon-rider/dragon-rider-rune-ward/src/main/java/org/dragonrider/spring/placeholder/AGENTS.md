# placeholder

Spring integration that replaces `@dragonriderProperty{...}` and `@dragonriderFeature{...}` placeholders in Spring bean definitions with values from a `DragonRider` instance. It runs as a `BeanFactoryPostProcessor` during context startup.

## Important files

- `DragonRiderPropertiesPlaceHolderConfigurer.java`: `BeanFactoryPostProcessor`, `BeanFactoryAware`, `Ordered`, `BeanNameAware`. `postProcessBeanFactory(ConfigurableListableBeanFactory)` (final) builds a `PropertiesPlaceHolderBeanDefinitionVisitor` and visits every bean definition except its own bean name. Any failure is logged and rethrown as `BeanInitializationException`.
  - Properties: `dragonrider` (`DragonRider`, get/set via `getDragonRider`/`setDragonRider`), `order` (int), `id` (String), plus `beanName` and `beanFactory` set by Spring awareness callbacks.
- `PropertiesPlaceHolderBeanDefinitionVisitor.java`: extends `BeanDefinitionVisitor`. Constructor `PropertiesPlaceHolderBeanDefinitionVisitor(DragonRider)` throws `IllegalArgumentException` if the argument is null, then copies `dragonrider.getProperties()` and `dragonrider.getFeatures()`. Overrides `resolveStringValue(String)` and delegates to `parseStringValue(...)`.
  - Constants: `PLACEHOLDER_PROPERTY_PREFIX = "@dragonriderProperty{"`, `PLACEHOLDER_FEATURE_PREFIX = "@dragonriderFeature{"`, `PLACEHOLDER_SUFFIX = "}"`.
  - Nested placeholders are resolved recursively. Circular references raise `BeanDefinitionStoreException`.
- `package-info.java`: package Javadoc only.

## Dependencies

- `org.dragonrider.DragonRider` (supplies properties and features)
- `org.dragonrider.property.Property`, `org.dragonrider.core.Feature`
- `org.dragonrider.exception.PropertyNotFoundException`, `FeatureNotFoundException`
- Spring `beans` and `core` (`BeanDefinitionVisitor`, `BeanFactoryPostProcessor`, `Ordered`)
- commons-logging (configurer) and SLF4J (visitor)

## Gotchas

- The configurer must be declared as a Spring bean with a `dragonrider` property set. Without it, the visitor constructor throws `IllegalArgumentException`.
- `postProcessBeanFactory` is `final`, so it cannot be overridden.
- Maps are copied from `DragonRider` at visitor construction. Later changes to the source are not seen by an already-built visitor.
- A missing property raises `PropertyNotFoundException`. An unresolvable value raises `BeanDefinitionStoreException`. Both are wrapped in `BeanInitializationException` by the configurer.
- The configurer skips its own bean definition, identified by `beanName`.
- The feature branch of `parseStringValue` is truncated in the provided source. Check the full file for how `FeatureNotFoundException` and feature values are handled.
- The visitor's `propertiesMap` and `featuresMap` fields are `HashMap`s and are not thread-safe. Keep visitors scoped to one bean-factory post-processing run.
