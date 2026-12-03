# tag

Test package for the DRAGONRIDER Spring tag/post-processor support in the `dragonrider-runeward` module. Its only content is `DRAGONRIDERBeanPostProcessorTest`, which exercises `AutowiredDRAGONRIDERBeanPostProcessor` through Spring XML contexts. No production classes live here.

## Files

- `DRAGONRIDERBeanPostProcessorTest.java` - JUnit 4 test class (`@Test`, `org.junit.Assert`).
  - `testPostProcessorNullBean()` - calls `postProcessAfterInitialization(null, null)` on a new `AutowiredDRAGONRIDERBeanPostProcessor` and expects `null`.
  - `testDRAGONRIDERTagOK()`, `testDRAGONRIDERTagEmpty()`, `testDRAGONRIDERTagAuthorisationManager()` - each loads a classpath XML context via `ClassPathXmlApplicationContext` (`springctx-dragonridergonridertags-1.xml`, `-2.xml`, `-3.xml`) and asserts `getBean("dragonrider")` is non-null.
  - `contextLocationparsing()` - asserts `ContextLocation.valueOf("NONE")` is non-null (`org.dragonrider.runeward.ContextLocation`).
  - Helper `checkFile(String)` builds the context from the given file name.
- `package-info.java` - empty package Javadoc placeholder ("Class to TODO"); no code.

## Dependencies

- `org.dragonrider.spring.autowire.AutowiredDRAGONRIDERBeanPostProcessor` (main code, outside this folder).
- `org.dragonrider.runeward.ContextLocation` (enum in the main source tree).
- The XML files `springctx-dragonridergonridertags-{1,2,3}.xml` must be on the test classpath (normally `src/test/resources`); they are not in this folder.

## Gotchas

- The XML context files are loaded from the classpath, not from this folder. A missing file fails the test at context creation, not with a clear assertion message.
- The tests only check that the `dragonrider` bean exists; they do not verify autowiring behavior itself.
- The file name `springctx-dragonridergonridertags-*.xml` contains a doubled "dragonrider" prefix; copy it exactly.
- Tests create `ClassPathXmlApplicationContext` instances without closing them.
- No subfolders.
