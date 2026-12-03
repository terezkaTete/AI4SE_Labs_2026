# dragonrider

This folder is the test root for the `org.dragonrider` package under `dragon-rider-security-spring/src/test/java`. It holds no test classes directly. Its tests are organized in subpackages, so look in the subfolder below for the actual test code.

## Files

- None directly in this folder.

## Subfolders

- `security/`: Tests for the `org.dragonrider.security` package. Look here when changing role checks, `DragonRider.check(...)`, or the security test configuration. See `security/AGENTS.md` for details.

## Gotchas

- This folder has no classes of its own, so changes here are usually structural, such as adding a new subpackage. Put new security tests under `security/`.
- Test setup pitfalls for the security tests (test XML on the classpath, the shared `SecurityContextHolder`, and no parallel runs) are documented in `security/AGENTS.md` and its `test/` subfolder.
