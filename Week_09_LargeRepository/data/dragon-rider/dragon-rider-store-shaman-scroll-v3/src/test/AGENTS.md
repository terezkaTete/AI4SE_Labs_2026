# test

Test sources and test input for the `dragon-rider-store-shaman-scroll-v3` module. This folder has no files of its own. Test code lives in `java/`, and XML test input lives in `resources/`.

## Files

- None directly in this folder.

## Subfolders

- `java/`: JUnit test sources under `java/org/dragonrider/`. Look here for test classes and the package path for new tests. See `java/AGENTS.md`.
- `resources/`: Test input XML, currently only `dragon-rider.xml` (feature toggles, groups, security roles, flip strategy). Look here when a test needs feature configuration. See `resources/AGENTS.md`.

## Gotchas

- Tests use JUnit 4 and Fongo (`com.github.fakemongo.junit.FongoRule`). Check the build setup before adding JUnit 5 tests that depend on JUnit 4 rules.
- Store tests need `test-dragonrider-features.xml` and `dragonrider.xml` on the test classpath, or store setup fails. Neither file is in `resources/`, which only contains `dragon-rider.xml`, so they must come from elsewhere on the classpath.
- In `dragon-rider.xml`, the `flipstrategy` on `forth` references features by uid (`third | second`). Renaming `third` or `second` breaks that expression.
- The flip strategy class is `org.dragon-rider.strategy.el.ExpressionFlipStrategy`. Its package contains a hyphen, unlike the `org.dragonrider` test package. It must be on the classpath for tests that load this file.
- `dragon-rider.xml` references `dragon-rider-1.2.0.xsd`. Keep it consistent with the schema version the parser expects.
- `enable` is a string attribute, and the values used are `"true"` and `"false"`.
