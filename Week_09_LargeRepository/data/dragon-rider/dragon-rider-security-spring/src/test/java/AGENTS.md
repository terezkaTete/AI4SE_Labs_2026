# java

Test source root for `dragon-rider-security-spring`. It holds no test classes itself. Test classes are in the `org` package tree beneath it, and this folder's AGENTS.md covers only that layout.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Test root for the `org` package tree. It has no test classes itself. See `org/AGENTS.md` for the `dragonrider/` subpackage and the security tests beneath it.

## Gotchas

- Don't add test classes directly in this folder. Put them in a subpackage that matches the production package, for example `org/dragonrider/security/` for `org.dragonrider.security`.
- Before changing test setup, read `org/AGENTS.md` and `org/dragonrider/AGENTS.md`. They list the setup pitfalls for the security tests.
