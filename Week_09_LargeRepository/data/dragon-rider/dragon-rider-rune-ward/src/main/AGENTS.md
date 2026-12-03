# main

This folder is the `src/main` tree of the `dragon-rider-rune-ward` Maven module. It holds no files of its own and groups the module's Java sources and classpath resources.

## Files

None directly in this folder.

## Subfolders

- `java/`: Java source root. All code is under `org/dragonrider/`: `runeward/` (feature flipping with `@Flip`, `FeatureAutoProxy`, `FeatureAdvisor`, `ContextLocation`) and `spring/` (XML namespace, field injection, placeholder resolution). Look here for any Java or Spring wiring code. See `java/AGENTS.md`.
- `resources/`: Classpath resources, currently the XSD `springns-tags-1.4.xsd` for the `springns` XML namespace. Look here for XML schema changes. See `resources/AGENTS.md`.
  - `resources/META-INF/`: `spring.handlers` and `spring.schemas`, which map the namespace and XSD to Spring. Look here when namespace resolution or schema validation fails.

## Gotchas

- New Java sources belong in a package under `java/org/dragonrider/`, not directly in `java/`.
- The integration needs a `DragonRider` bean with id `dragonrider` in the same Spring context. `FeatureAdvisor` also autowires `ApplicationContext`, so that must be a bean too.
- Feature proxying is interface-based. `FeatureAutoProxy` ignores a `@Flip` on a concrete class alone.
- Placeholders resolve on bean definitions before instantiation, and field injection runs after initialization. Objects created with `new` outside the container get neither.
- The schema file name carries a version (`1.4`). If it changes, update the matching `spring.schemas` entry in `resources/META-INF/` and every XML file that references the old location.
- XSD errors surface when the Spring context loads, not at build time.
