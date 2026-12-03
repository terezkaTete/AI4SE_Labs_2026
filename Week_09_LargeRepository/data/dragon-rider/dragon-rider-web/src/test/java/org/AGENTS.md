# org

Root of the test source tree for the `dragon-rider-web` module, under the `org` package. This folder holds no test classes itself. Test code lives in subfolders that mirror the main source package layout.

## Files

None directly in this folder.

## Subfolders

- `dragonrider/`: Test sources for the `org.dragonrider` package tree, with no test classes at its own level. Look here when locating or adding tests for `org.dragonrider` classes. See `dragonrider/AGENTS.md` for details.
- `dragonrider/web/`: Test sources for the web layer, mirroring `org.dragonrider.web`. Look here for web class tests. See `dragonrider/web/AGENTS.md`.

## Gotchas

- Place a test in the folder that matches its main class's package. For example, a test for a class in `org.dragonrider.web.taglib` belongs in `dragonrider/web/taglib/`.
- Tests in this tree use JUnit 4, Mockito, and Spring's `MockPageContext`, as described in `dragonrider/web/AGENTS.md`.
- Tests that verify `DragonRider` calls use a Mockito spy, so `DragonRider` must not be made `final`. See `dragonrider/web/taglib/AGENTS.md` for setup details.
- Each test method starts from a fresh `setUp()` (`@Before`), so tests share no state.
