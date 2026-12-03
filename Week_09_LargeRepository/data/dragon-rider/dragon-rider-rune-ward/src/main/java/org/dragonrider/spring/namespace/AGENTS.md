# namespace

Spring XML namespace support for the `dragonrider` tags. It maps `<dragonrider:...>` elements to bean definitions that create the DragonRider context and its placeholder configurer. Package `org.dragonrider.spring.namespace`.

## Files

- `DragonRiderNameSpaceHandler.java`: `NamespaceHandlerSupport` subclass. The constructor registers `DragonRiderBeanDefinitionParser` for tag `dragonrider` and `DRAGONRIDERPlaceHolderBeanDefinitionParser` for tag `property-placeholder`. `init()` only logs.
- `DragonRiderBeanDefinitionParser.java`: `AbstractSimpleBeanDefinitionParser` for `<dragonrider:dragonrider>`. `getBeanClass()` returns `DragonRider.class`. `postProcess()` reads the attributes below and sets properties on the bean definition:
  - `fileName`: creates `InMemoryRelicVault` and `InMemoryPropertyStore` from the file and sets the `relicvault` and `propertiesStore` properties.
  - `autocreate`: only logged; no property is set.
  - `authManager`: a `RuntimeBeanReference` to that bean id, set as the `authorizationsManager` property.
- `DRAGONRIDERPlaceHolderBeanDefinitionParser.java`: `BeanDefinitionParser` for `<dragonrider:property-placeholder>`. `parse()` builds a `DragonRiderPropertiesPlaceHolderConfigurer` definition with property `dragonrider` (a reference to bean `dragonrider`) and `order` = 2. It registers the definition under id `dragonrider.placeholder` unless the parser context is nested. The `id` property is set to `dragonrider.placeholderconfigurer`.
- `DragonRiderNameSpaceConstants.java`: final-style constants class (private constructor). Holds `PREFIX` (`dragonrider:`), tag names (`property-placeholder`, `dragonrider`), attribute names (`id`, `autocreate`, `fileName`, `authManager`, `storeProperty`, `storeFeature`, `auditRepository`), and bean ids (`dragonrider.placeholderconfigurer`, `dragonrider.placeholder`).
- `package-info.java`: package Javadoc only.

## Gotchas

- Bean id `dragonrider` is hard-coded. The placeholder parser references it, so a `<dragonrider:dragonrider>` element (or another bean with that id) must exist in the same context.
- `fileName` is read as an attribute in `postProcess()`, so the stores are created at parse time, not at runtime.
- `storeProperty`, `storeFeature` and `auditRepository` are defined as constants but are not read by any parser in this folder.
- `autocreate` is logged but not applied here.
- `DragonRiderBeanDefinitionParser` logs with `DragonRiderBeanDefinitionParser` as logger name, and `DRAGONRIDERPlaceHolderBeanDefinitionParser` does the same, so log filtering by class name may be misleading.
- Namespace handler and parsers are discovered through Spring's `spring.handlers` / `spring.schemas` mapping, which is not in this folder.

## Subfolders

None.
