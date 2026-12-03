# test

Unit tests for the `org.dragonrider.security` package of the `dragonrider-security-spring` module. Two JUnit 4 test classes verify that `DragonRider.check(...)` honours Spring Security roles held in `SecurityContextHolder`.

## Files

- `FlipSecurityTests.java`: plain JUnit 4 test (`@Test testIsAuthenticatedAndAuthorized`). Builds a `DragonRider` in `@Before` from `"test-dragonrider-security-spring.xml"` and sets `SpringSecurityAuthorisationManager` via `setAuthorizationsManager(...)`. Asserts `getAuthorizationsManager().getCurrentUserName()` equals `"user1"`, that `check("first")` is true (ROLE_USER) and `check("third")` is false.
- `FlipSecurityTests2.java`: Spring-integrated variant. Annotated `@RunWith(SpringJUnit4ClassRunner.class)` and `@ContextConfiguration(locations = {"classpath:*applicationContext-dragonrider-security.xml"})`. Uses the same `@Before`/`@After` setup and the same `check("first")` / `check("third")` assertions, but does not assert the current user name.

## Gotchas

- Both classes build their own `DragonRider` from `test-dragonrider-security-spring.xml` on the test classpath. That file must exist in test resources or `setUp` fails.
- `FlipSecurityTests2` loads a Spring context from the pattern `classpath:*applicationContext-dragonrider-security.xml`. The Spring context is not used to create the `DragonRider` in `setUp`, so the context config is loaded but the test still relies on the `new DragonRider(...)` instance.
- `@Before` replaces the global `SecurityContextHolder` context with a `SecurityContextImpl` holding a `UsernamePasswordAuthenticationToken` for `user1` with `ROLE_USER`. `@After` restores the previously saved context. Tests must not run in parallel, since `SecurityContextHolder` is thread-local by default.
- Both tests use the same credentials and expectations, so changes to the `ROLE_USER` mapping in the test XML affect both classes.
- Tests reference the `check` keys `"first"` and `"third"`. These are defined in the XML configuration, not in this folder.

## Subfolders

(none)
