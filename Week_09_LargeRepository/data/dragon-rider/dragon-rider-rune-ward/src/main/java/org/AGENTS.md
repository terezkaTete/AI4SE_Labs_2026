# org

This folder is the top-level package directory (`org`) of the DragonRider sources in `dragon-rider-rune-ward/src/main/java`. It has no classes of its own and only leads to the `org.dragonrider` package, which holds the Spring integration.

## Files

None. This folder only groups subpackages.

## Subfolders

- `dragonrider/`: The root package `org.dragonrider` with no classes of its own. It contains `runeward/` (feature flipping through Spring AOP: `@Flip`, `ContextLocation`, `FeatureAutoProxy`, `FeatureAdvisor`) and `spring/` (XML namespace, field injection, and placeholder resolution). Look here for any feature or Spring wiring code. See `dragonrider/AGENTS.md` for details.

## Gotchas

- Work in the subpackages, not here. Nothing in `org/` itself is compiled code, so new classes belong under `org/dragonrider/`.
- The bean id `dragonrider` links the parts of the integration. The namespace parser, the autowiring processor, and the placeholder configurer all need a `DragonRider` bean with that id in the same Spring context.
- `FeatureAdvisor` autowires `DragonRider` and `ApplicationContext`, so both must be Spring beans.
- Feature proxying is interface-based. A `@Flip` on a concrete class alone is ignored by `FeatureAutoProxy`.
- Placeholders are resolved on bean definitions before instantiation, and field injection happens after initialization. Objects created with `new` outside the container get neither.
- The namespace handler mapping (`spring.handlers` and `spring.schemas`) is not in this source tree.
