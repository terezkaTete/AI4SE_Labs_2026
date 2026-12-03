# java

This folder is the Java source root (`src/main/java`) of the `dragon-rider-rune-ward` module. It has no classes of its own. All code lives under the `org/` package tree, which holds the DragonRider Spring integration.

## Files

None directly in this folder.

## Subfolders

- `org/`: Top-level package directory with no classes of its own. It leads to `org/dragonrider/`, which contains the `runeward/` feature-flipping code (`@Flip`, `ContextLocation`, `FeatureAutoProxy`, `FeatureAdvisor`) and the `spring/` XML namespace, field injection, and placeholder resolution. Look there for any feature or Spring wiring code. See `org/AGENTS.md` and `org/dragonrider/AGENTS.md` for details.

## Gotchas

- Put new Java sources in a package under `org/dragonrider/`, not directly in this folder.
- The bean id `dragonrider` links the integration. The namespace parser, the autowiring processor, and the placeholder configurer all need a `DragonRider` bean with that id in the same Spring context.
- `FeatureAdvisor` autowires `DragonRider` and `ApplicationContext`, so both must be Spring beans.
- Feature proxying is interface-based. A `@Flip` on a concrete class alone is ignored by `FeatureAutoProxy`.
- Placeholders are resolved on bean definitions before instantiation, and field injection happens after initialization. Objects created with `new` outside the container get neither.
- The namespace handler mapping (`spring.handlers` and `spring.schemas`) is not in this source tree.
