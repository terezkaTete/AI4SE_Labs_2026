# test

Test resources root for the `dragon-rider-web` module. This folder holds no files directly. The Java test sources live under `java/`.

## Files

None directly in this folder.

## Subfolders

- `java/`: Root of the Java test source tree for `dragon-rider-web`, with test code under `java/org/`. Look here when adding or locating tests. See `java/AGENTS.md`.

## Gotchas

- Do not add test classes to this folder. Place each test under `java/` in the folder that matches its main class's package, as described in `java/AGENTS.md`.
- Tests use JUnit 4, Mockito, and Spring's `MockPageContext`. See `java/AGENTS.md` and `java/org/AGENTS.md` for details.
- Tests that verify `DragonRider` calls use a Mockito spy, so `DragonRider` must not be made `final`. Setup details are in `java/org/dragonrider/web/taglib/AGENTS.md`.
