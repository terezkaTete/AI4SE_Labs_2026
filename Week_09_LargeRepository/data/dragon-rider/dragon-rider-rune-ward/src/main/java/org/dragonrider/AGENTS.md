# dragonrider

This folder is the root package (`org.dragonrider`) of the DragonRider Spring integration. It has no classes of its own. Its code is split between `runeward/` (feature flipping through Spring AOP) and `spring/` (XML namespace, field injection, and placeholder resolution).

## Files

None. This folder only groups subpackages.

## Subfolders

- `runeward/`: `@Flip` annotation, `ContextLocation` enum, and the `FeatureAutoProxy` and `FeatureAdvisor` classes that proxy beans and switch behavior when a feature is off or routed to an alternate bean or class. Look here for feature flipping.
- `spring/`: Spring integration with no files of its own. Its subfolders are `autowire/` (field injection for `@DRAGONRIDERProperty` and `@DRAGONRIDERFeature`), `namespace/` (`<dragonrider:dragonrider>` and `<dragonrider:property-placeholder>` XML parsing), and `placeholder/` (`@dragonriderProperty{...}` and `@dragonriderFeature{...}` resolution in bean definitions). Look here for Spring wiring.

## Gotchas

- The bean id `dragonrider` links the pieces. The namespace parser, the autowiring processor, and the placeholder configurer all need a `DragonRider` bean with that id in the same context.
- `FeatureAdvisor` autowires `DragonRider` and `ApplicationContext`, so both must be available as Spring beans.
- Feature proxying is interface-based. A `@Flip` on a concrete class alone is ignored by `FeatureAutoProxy`.
- Placeholders are resolved on bean definitions before instantiation. Field injection happens after initialization. Objects created with `new` outside the container get neither.
- `AutowiredDRAGONRIDERBeanPostProcessor` is registered only if component scanning covers `org.dragonrider.spring.autowire`.
- The namespace handler mapping (`spring.handlers` and `spring.schemas`) is not in this folder.
