# dragonrider

Test sources for the `org.dragonrider` package tree of the dragon-rider web module. This folder holds no test classes directly; tests are grouped in subfolders that mirror the main package layout.

## Files

None directly in this folder.

## Subfolders

- `web/`: Test sources for the web layer, mirroring the main package `org.dragonrider.web`. Look here when writing or changing tests for web classes. See `web/AGENTS.md` for its own contents.

## Gotchas

- Put a test in the folder that matches its main class's package. For example, a test for a class in `org.dragonrider.web.taglib` belongs in `web/taglib/`.
- Tests in this tree use JUnit 4, Mockito, and Spring's `MockPageContext`, as described in `web/AGENTS.md`.
- Tests that verify `DragonRider` calls use a Mockito spy, so `DragonRider` must not be made `final`. See `web/taglib/AGENTS.md` for the setup details.
- Each test method starts from a fresh `setUp()` (`@Before`), so tests share no state.
