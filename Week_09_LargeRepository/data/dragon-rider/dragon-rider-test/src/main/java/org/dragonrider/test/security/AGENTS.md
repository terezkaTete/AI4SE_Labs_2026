# security

Purpose: Test helper package for the dragon-rider security API. It provides a simple in-memory implementation of `org.dragonrider.security.AuthorizationsManager` used to exercise permission checks in tests. The package-info.java has only a placeholder Javadoc ("Class to TODO").

## Files

- `DefaultAuthorisationManager.java` - Implements `AuthorizationsManager` (from the `org.dragonrider.security` package, outside this folder) with plain in-memory `Set<String>` fields.
  - Constructors:
    - `DefaultAuthorisationManager()` - empty sets, `userName` null.
    - `DefaultAuthorisationManager(Set<String> user, Set<String> all)` - sets user and all permissions.
    - `DefaultAuthorisationManager(Set<String> user, Set<String> all, String userName)` - delegates to the two-arg constructor, then sets `userName`.
  - Methods:
    - `getCurrentUserName()` - returns `userName`.
    - `getCurrentUserPermissions()` / `setCurrentUserPermissions(Set<String>)` - user permission set.
    - `listAllPermissions()` / `setAllPermissions(Set<String>)` - full permission set.
    - `toJson()` - returns the class name string (`DefaultAuthorisationManager.class.getName()`), not a JSON document.
- `package-info.java` - Package declaration and Javadoc placeholder. No code.

## Gotchas

- Sets are stored by reference: the constructors and setters keep the caller's `Set` instance, so later mutations by the caller change the manager's state.
- No defensive copies or null checks; passing `null` sets will cause later calls to return `null`.
- `toJson()` does not serialize anything despite its name.
- Not thread-safe: the fields are plain `HashSet`s or caller-supplied sets with no synchronization.
- No configuration keys, annotations, or init-params; instances are created directly in code, typically from tests.

## Subfolders

None.
