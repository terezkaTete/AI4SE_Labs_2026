# java

Root of the Java test source tree for the `dragon-rider-web` module. This folder holds no test classes itself. Test code is under the `org` package and mirrors the main source package layout.

## Files

None directly in this folder.

## Subfolders

- `org/`: Test sources for the `org` package tree, including `org.dragonrider` and `org.dragonrider.web`. Look here when locating or adding tests. See `org/AGENTS.md`.

## Gotchas

- Place each test in the folder that matches its main class's package. For example, a test for `org.dragonrider.web.taglib` classes goes under `org/dragonrider/web/taglib/`.
- Tests use JUnit 4, Mockito, and Spring's `MockPageContext` (see `org/AGENTS.md` and `org/dragonrider/web/AGENTS.md`).
- Tests that verify `DragonRider` calls use a Mockito spy, so `DragonRider` must not be made `final`. Setup details are in `org/dragonrider/web/taglib/AGENTS.md`.
- Each test method starts from a fresh `setUp()` (`@Before`), so tests share no state.
