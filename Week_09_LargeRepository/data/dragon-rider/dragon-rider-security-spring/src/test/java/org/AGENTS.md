# org

This folder is the test root for the `org` package tree under `dragon-rider-security-spring/src/test/java`. It has no test classes of its own. The tests live in subpackages, so look in the subfolders below.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Test root for the `org.dragonrider` package. It has no test classes itself and points to `security/` for the security tests. See `dragonrider/AGENTS.md`.

## Gotchas

- Adding a test class directly in this folder puts it outside the package layout the subfolders use. Place new tests in a subpackage that matches the production package, such as `dragonrider/security/` for `org.dragonrider.security`.
- The `dragonrider/AGENTS.md` file lists the setup pitfalls for the security tests: test XML on the classpath, the shared `SecurityContextHolder`, and no parallel runs. Check it before changing test setup.
- This file only covers the folder structure. The details of individual test classes are in the AGENTS.md files of the subfolders.
