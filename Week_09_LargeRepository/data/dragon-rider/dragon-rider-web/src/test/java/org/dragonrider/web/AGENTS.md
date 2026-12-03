# web

Test sources for the web layer of dragon-rider, mirroring the main package `org.dragonrider.web`. This folder has no test classes of its own; the tests live in subfolders grouped by web package. Tests use JUnit 4, Mockito, and Spring's `MockPageContext`.

## Files

None directly in this folder.

## Subfolders

- `taglib/`: Unit tests for the JSP tag handlers in `org.dragonrider.web.taglib`. Currently contains `FeatureTagEnableTest`, which covers `FeatureTagEnable`'s feature-toggle rendering and HTTP session sharing. Look here when changing JSP tag behavior or the feature-toggle check.

## Gotchas

- Test classes here must follow the package layout of the main sources (`org.dragonrider.web.<subpackage>`), so a test for a class in `org.dragonrider.web.taglib` belongs in `taglib/`.
- Tests that verify `DragonRider` calls rely on a Mockito spy, so `DragonRider` must stay non-final. See `taglib/AGENTS.md` for the details of that setup.
- Each test method starts from a fresh `setUp()` (`@Before`), so tests in this tree share no state.
