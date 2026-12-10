---
name: java-unit-test-generation
description: Generate JUnit unit tests for a Java project (Maven or Gradle) that maximise branch coverage (JaCoCo) and mutation score (PIT). Use when the user asks to write, generate or improve unit tests for Java classes or a Java repository, or to raise its coverage or mutation score.
---
<!-- Created by Claude Code (model: claude-opus-5-5) -->

# Java unit test generation

Goal: a test suite that **(1) compiles and passes**, **(2) runs every branch** of the production code and
**(3) fails when the code is changed slightly** (PIT mutants). The score is branch coverage + mutation score.
A suite that does not compile, or has even one failing test, makes the coverage and mutation tools fail and
scores nothing, so a green suite always comes first.

## Hard rules

1. **Do not change production code or build files** (`src/main/**`, `pom.xml`, `build.gradle*`, `settings*`).
   Use only test libraries the build already declares. Do not add dependencies.
2. **The code is the oracle.** Expected values come from reading the code and confirming by running it, not
   from what the method "should" do. If the code looks buggy, assert what it actually does.
3. **Match the project's Java version** (`maven.compiler.release` / `source`, `<release>`, `sourceCompatibility`).
   For Java 8 do not use `var`, `List.of`, `Set.of`, `Map.of`, text blocks, records, switch expressions,
   `String.repeat`, `isBlank`, `strip`. Use `Arrays.asList`, `Collections.*`, string concatenation.
4. **Deterministic and fast.** No `Thread.sleep`, network, real clocks, unseeded randomness, reliance on
   `HashMap`/`HashSet` iteration order, or files outside `@TempDir` (JUnit 5) / `TemporaryFolder` (JUnit 4).
   Prefer `StringReader`, `StringWriter`, `ByteArrayInputStream/OutputStream` over files. Each test well under
   one second: PIT reruns the tests hundreds of times.
5. **Keep existing tests working.** Do not delete or edit them unless the user asks. Put new tests in
   `src/test/java`, **in the same package** as the class under test (this gives access to package-private
   members). Name the file `<Class>GeneratedTest.java` if `<Class>Test.java` already exists, else `<Class>Test.java`.
6. **Never leave a failing, `@Disabled`, `@Ignore` or commented-out test.** Fix it or delete it.
7. Work alone in this repository: no subagents, no web access, no downloads beyond what the build tool
   itself fetches.

## Workflow

### Step 1: Reconnaissance (once)

- **Build tool:** `pom.xml` → Maven (`./mvnw` if present, else `mvn`). `build.gradle(.kts)` → Gradle
  (`./gradlew` if present, else `gradle`). Always run Maven with `-B`.
- **Test stack:** search the build file for `junit-jupiter` (JUnit 5), `junit:junit` / `<artifactId>junit</artifactId>`
  (JUnit 4), `mockito`, `assertj`, `hamcrest`. Prefer JUnit 5 when both are present. Use Mockito/AssertJ only if declared.
- **Java version:** see rule 3.
- **Tools configured?** Search the build file for `jacoco` and `pitest`.
- **Conventions:** open one or two existing test files, if any, and copy their style (imports, assertion library).
- **Quiet build flags:** if the build runs checkers (checkstyle, spotbugs, pmd, apache-rat, japicmp,
  animal-sniffer, enforcer), skip them during your own runs, e.g. Maven
  `-Dcheckstyle.skip -Dspotbugs.skip -Dpmd.skip -Drat.skip -Djapicmp.skip -Danimal.sniffer.skip`.
- **Smoke test:** run the existing suite once (`mvn -B -q test <flags>`) to confirm the build works before writing anything.
- **Class list:** `find src/main/java -name '*.java'`. Every class with logic gets tests, because coverage is
  measured over all of them. Do the classes with the most branches first. Skip only interfaces without default
  methods and pure constant holders. For enums, cover `values()`, `valueOf()` and every method.

### Step 2: Analyse one class

Read the **whole** class, then write a short checklist (a comment block at the top of your test file is fine;
delete it at the end) of everything a test must reach:

- every `if` / `else if` / `else`, ternary `?:`, `switch` case **and** `default`;
- every operand of `&&` and `||` as both true and false: JaCoCo counts each one as two branches;
- loops with 0, 1 and several iterations; early `return`/`break`/`continue`;
- every `catch` block (force the exception with a stub that throws, e.g. a `Reader` whose `read` throws `IOException`);
- null checks, `instanceof` checks, argument validation (`IllegalArgumentException`, `NullPointerException`);
- `equals`: same object, `null`, other type, equal copy, and one object per field that differs; `hashCode` of equal objects;
- every comparison `<`, `<=`, `>`, `>=`: note the limit and plan inputs at **limit − 1, limit, limit + 1**;
- constructors, static factories, builders, every getter and setter, `toString`.

Reach private code through the public or package-private API. For collaborators, use Mockito if declared,
otherwise a small hand-written stub or anonymous subclass.

### Step 3: Write tests that kill mutants

PIT's default mutators and how to kill each one:

| Mutator | What it changes | How to kill it |
|---|---|---|
| Conditionals boundary | `<` ↔ `<=`, `>` ↔ `>=` | Inputs exactly at the boundary; assert the exact result |
| Negate conditionals | `==` ↔ `!=`, `<` ↔ `>=`, `if (x)` ↔ `if (!x)` | Test both outcomes and assert results that differ |
| Math | `+` ↔ `-`, `*` ↔ `/`, `%`, `&`, `|`, `<<` ... | Assert exact numbers. Use operands where the operations differ (avoid 0 and 1) |
| Increments | `i++` ↔ `i--` | Assert exact counts, sizes, indices, positions |
| Invert negatives | `-x` → `x` | Use non-zero values and assert the sign |
| Return values | return `null`, `""`, `0`, `false`/`true`, empty collection | Assert the **exact** value returned, for both `true` and `false` cases |
| Void method calls | removes a call to a void method | Assert its side effect: changed state, written output, `verify(...)` on a mock |

Assertion rules:

- Use `assertEquals(expected, actual)` with exact values. Avoid weak checks such as `assertNotNull`,
  `assertTrue(list.size() > 0)` or "no exception thrown" when an exact value can be checked.
- Compare whole collections, arrays (`assertArrayEquals`) and strings, not just one element or the length.
- After any method that changes state, assert the observable state (getters, `toString`, output written).
  Also assert values that must stay **unchanged**: this kills mutants that remove an assignment.
- For exceptions use `assertThrows`, and assert the message when the code builds it from data.
- For builders and options, assert the getter **and** that the option changes behaviour (e.g. a different output).
- One behaviour per test method, with a descriptive name (`parseReturnsEmptyListForBlankInput`). Several
  asserts in one test are fine. Use `@ParameterizedTest` (JUnit 5, `junit-jupiter-params`) for tables of inputs.

### Step 4: Compile, run, fix (at most 3 rounds per class)

- Run only the new test class: Maven `mvn -B -q test -Dtest=FooTest -Dsurefire.failIfNoSpecifiedTests=false <flags>`,
  Gradle `./gradlew test --tests 'com.example.FooTest'`.
- **Compile error:** fix it (check rule 3 first).
- **Failing assertion:** re-read the code. If your expectation was wrong, change it to the real behaviour.
- If a test still fails after two attempts, **delete that test method**.
- Go on to the next class only when this one is green.

### Step 5: Measure and fill gaps (at most 2 rounds for the whole project)

**Branch coverage (JaCoCo).** If JaCoCo is configured: `mvn -B test jacoco:report <flags>`. If not:
`mvn -B org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.12:report <flags>`.
Gradle with the `jacoco` plugin: `./gradlew test jacocoTestReport`. Then list the gaps:

```bash
python3 <this skill's folder>/scripts/coverage_gaps.py jacoco target/site/jacoco/jacoco.xml
```

It prints, per class, the source lines with missed branches and the lines never run. Without Python, open
`target/site/jacoco/<package>/<Class>.java.html`: lines marked `pc` (partly covered) or `nc` (not covered) are the gaps.
For each gap, write a test that reaches it, or decide it is unreachable (defensive code) and move on.

**Mutation score (PIT)**, only if `pitest` is configured in the build (it is slow):

```bash
mvn -B test-compile org.pitest:pitest-maven:mutationCoverage -DoutputFormats=XML,HTML -DtimestampedReports=false <flags>
python3 <this skill's folder>/scripts/coverage_gaps.py pit target/pit-reports/mutations.xml
```

You can try to limit the run with `-DtargetClasses=com.example.Foo -DtargetTests='com.example.*'`, but a
`<targetClasses>` set in the POM overrides that. The script lists `SURVIVED` and `NO_COVERAGE` mutants with
their line and description. For each, add an assertion that would fail under that change (see the table in Step 3).
Some mutants are equivalent (the change does not alter behaviour) and cannot be killed: skip them.

### Step 6: Final check

- Run the **whole** suite: `mvn -B test <flags>` / `./gradlew test`. It must report 0 failures and 0 errors.
- Check that no production or build file changed (`git status` if the project is a git repository).
- Remove scratch checklists from the test files.
- Tell the user: classes tested, number of tests added, and the coverage/mutation numbers if you measured them.

## Templates

JUnit 5:

```java
package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class FooTest {

    @Test
    void sizeAtLimitIsAccepted() {
        assertEquals(10, new Foo(10).size());
    }

    @Test
    void sizeAboveLimitIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Foo(11));
        assertEquals("size > 10: 11", e.getMessage());
    }
}
```

JUnit 4: `import org.junit.Test;`, `import static org.junit.Assert.*;`, the class and methods must be `public`,
use `assertThrows` (JUnit 4.13+) or `@Test(expected = X.class)`.

## Pitfalls

- **Line endings:** if the code uses `System.lineSeparator()` or a constant such as `"\r\n"`, build expected
  strings from the same value instead of hard-coding `"\n"`.
- **Locale:** pass an explicit `Locale` or avoid asserting locale-formatted numbers and dates.
- **Static or shared state:** reset it in `@AfterEach` / `@After`.
- **Floating point:** `assertEquals(expected, actual, 1e-9)`.
- **Closeable resources:** use try-with-resources in tests and assert behaviour after `close()` when the class defines it.
