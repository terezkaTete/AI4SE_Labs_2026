# security

This folder holds no source files directly. It is the package-level folder for the `org.dragonrider.security` tests, and the JUnit 4 test classes are in the `test/` subfolder.

## Files

- None directly in this folder.

## Subfolders

- `test/`: JUnit 4 tests `FlipSecurityTests` and `FlipSecurityTests2`, which verify that `DragonRider.check(...)` honours roles held in `SecurityContextHolder`. Look here when changing role checks or the test security XML.

## Gotchas

- The tests in `test/` need `test-dragonrider-security-spring.xml` on the test classpath. Without it, `setUp` fails.
- `FlipSecurityTests2` loads a Spring context from `classpath:*applicationContext-dragonrider-security.xml`, but its `DragonRider` is still created with `new DragonRider(...)` in `setUp`, not from that context.
- `@Before` replaces the global `SecurityContextHolder` context with a `SecurityContextImpl` holding a `UsernamePasswordAuthenticationToken` for `user1` with `ROLE_USER`. `@After` restores the saved context. Do not run these tests in parallel, because the holder is thread-local by default.
- Both test classes use the same credentials and expectations, so changing the `ROLE_USER` mapping in the test XML affects both.
- The check keys `"first"` and `"third"` are defined in the XML configuration, not in this folder.
