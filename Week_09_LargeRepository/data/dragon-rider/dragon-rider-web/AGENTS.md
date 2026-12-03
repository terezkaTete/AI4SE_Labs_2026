# dragon-rider-web

Web module of the dragon-rider Maven project (`artifactId` `dragon-rider-web`, packaging `jar`, parent `org.dragon-rider:dragon-rider-parent:1.8.3`). It adds servlet, JSP/JSTL, and Thymeleaf support on top of `dragon-rider-core`. Java sources and resources are in `src/`.

## Important files

- `pom.xml`: Build descriptor. Sets the `license.licenseResolver` property to `${project.baseUri}/../src/license`, which points outside this folder.
- `src/`: Source root for the module. See Subfolders.

## Dependencies (from `pom.xml`)

- `dragon-rider-core` (`${project.version}`): the core module this web module builds on. The web code works with its classes.
- `commons-io`, `commons-fileupload`: general I/O and multipart upload support.
- `javax.servlet:servlet-api` and `javax.servlet.jsp:jsp-api`: `provided` scope. The servlet container supplies them at runtime and they are not packaged.
- `javax.servlet:jstl`, `org.apache.taglibs:taglibs-standard-impl:1.2.5` (commented as fixing issue #241), `javax.activation:activation:1.1.1`, `javax.xml.bind:jaxb-api:2.3.1`: JSP tag library and runtime support. The last two versions are pinned here.
- `org.thymeleaf:thymeleaf:3.0.11.RELEASE`: templating engine.
- `org.slf4j:jcl-over-slf4j`: routes Jakarta Commons Logging calls to SLF4J.
- Test scope: `junit`, `mockito-core`, `spring-test`, and `javax.servlet:javax.servlet-api:3.1.0`.

## Subfolders

- `src/`: Source root for the module, split into `main/` (production code and resources) and `test/` (tests). Read `src/AGENTS.md` first, then the AGENTS.md files in its subfolders for the classes and resources.

## Gotchas

- The `servlet-api` dependency is `provided`, so the runtime container must supply the servlet and JSP APIs. The test-scoped `javax.servlet-api` 3.1.0 is only for compiling and running tests.
- Dependency versions for `activation`, `jaxb-api`, `taglibs-standard-impl`, and `thymeleaf` are pinned in this POM. Changing them can affect JSP and template behavior.
- `dragon-rider-core` is resolved at `${project.version}`. Build it from the same reactor, or install a matching version, before building this module alone.
- For servlet configuration (`web.xml`, `DragonRiderServlet` init-params such as `SERVLETPARAM_RUNEPROVIDER`), see `src/AGENTS.md`.
