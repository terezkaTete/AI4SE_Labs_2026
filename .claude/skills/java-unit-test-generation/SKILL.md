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
   itself fetches. Keep scratch files inside the project's `target/` (or `build/`) folder, never in `/tmp`.
8. **Every new test file starts with the same header as the project's existing source files** (licence
   comment, copyright notice), copied verbatim from a file in `src/main/java`. Many builds run a licence
   checker (e.g. Apache RAT) that **fails the whole build** on a file without it, and then nothing is measured.
9. **The suite must pass the project's normal build, not just your shortcut runs.** Skip flags are allowed
   while iterating, but the final check (Step 6) runs the plain build with no skip flags.

## Workflow

### Step 1: Reconnaissance (once)

- **Build tool:** `pom.xml` → Maven (`./mvnw` if present, else `mvn`). `build.gradle(.kts)` → Gradle
  (`./gradlew` if present, else `gradle`). Always run Maven with `-B`.
- **Test stack:** search the build file for `junit-jupiter` (JUnit 5), `junit:junit` / `<artifactId>junit</artifactId>`
  (JUnit 4), `mockito`, `assertj`, `hamcrest`. Prefer JUnit 5 when both are present. Use Mockito/AssertJ only if declared.
- **Java version:** see rule 3.
- **Tools configured?** Search the build file for `jacoco` and `pitest`.
- **Conventions:** open one or two existing test files, if any, and copy their style (imports, assertion library).
- **Header:** print the first lines of one production file (`head -20 src/main/java/.../SomeClass.java`) and
  save its header comment as `target/header.txt`. Start every test file with it (rule 8).
- **Fast-iteration flags:** if the build runs checkers (checkstyle, spotbugs, pmd, apache-rat, japicmp,
  animal-sniffer), you may skip them while iterating, e.g. Maven
  `-Dcheckstyle.skip -Dspotbugs.skip -Dpmd.skip -Drat.skip -Djapicmp.skip -Danimal.sniffer.skip`. Below,
  `<flags>` means these. They hide real failures, so Step 6 runs without them.
- **Smoke test:** run the build once **without** flags (`mvn -B -q test`) to see which checks it runs and that it
  works before you write anything.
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
- **Parsers, lexers, readers, formatters** (anything that walks characters or tokens): for every special
  character or token (separator, quote, escape, comment marker, `\r`, `\n`, `\r\n`, end of input), test it at
  the start, in the middle and at the end of the input, doubled, and right before end of input. Assert the
  complete output (every token/field, its type and its text), not just the count.

### Step 4: Compile, run, fix (at most 3 rounds per class)

- Run only the new test class: Maven `mvn -B -q test -Dtest=FooTest -Dsurefire.failIfNoSpecifiedTests=false <flags>`,
  Gradle `./gradlew test --tests 'com.example.FooTest'`.
- **Compile error:** fix it (check rule 3 first).
- **Failing assertion:** re-read the code. If your expectation was wrong, change it to the real behaviour.
- If a test still fails after two attempts, **delete that test method**.
- Go on to the next class only when this one is green.

### Step 5: Measure and fill gaps (both parts are required)

`<skill>` below is this skill's folder (the folder containing this `SKILL.md`).

**5a. Branch coverage (JaCoCo).** Maven, first try the build's own JaCoCo setup:
`mvn -B test jacoco:report <flags>`. If Maven says it has no `jacoco` plugin, use
`mvn -B org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.12:report <flags>`
(if that version cannot be resolved offline, use the version found in `~/.m2/repository/org/jacoco/jacoco-maven-plugin/`).
Gradle with the `jacoco` plugin: `./gradlew test jacocoTestReport`. Then run **exactly**:

```bash
python3 <skill>/scripts/coverage_gaps.py jacoco target/site/jacoco/jacoco.xml
```

It prints, per class, the source lines with missed branches and the lines never run. Without Python, open
`target/site/jacoco/<package>/<Class>.java.html`: lines marked `pc` (partly covered) or `nc` (not covered) are the gaps.

**Work through the list class by class, line by line, and do not stop early.** Large classes usually hide most
of the gaps, so give them the same care as small ones. For **every** listed line:

1. open the source line and read the condition: which operand or outcome is missing?
2. write a test that produces exactly that outcome (the input that makes that operand true/false, the `catch`
   that needs a throwing stub, the loop that needs zero iterations ...);
3. only if no input through the public or package-private API can reach it, mark it **unreachable** and write
   it down as `Class:line – reason` (e.g. "default branch of a switch over all enum values").

Rerun 5a after each class or two (up to 3 reruns) until every remaining line in the output is on your
unreachable list. Each gap closed here raises the score directly.

**5b. Mutation score (PIT).** **Required** whenever `pitest` appears in the build file (or a parent POM it uses).
Run it at least once after 5a, even if it takes several minutes:

```bash
mvn -B test-compile org.pitest:pitest-maven:mutationCoverage -DoutputFormats=XML,HTML -DtimestampedReports=false <flags>
python3 <skill>/scripts/coverage_gaps.py pit target/pit-reports/mutations.xml
```

(If `mutations.xml` is somewhere else, `find target -name mutations.xml`.) The script lists `SURVIVED` and
`NO_COVERAGE` mutants with line, method and description. Go through **every** listed mutant: open the line, and
add or sharpen an assertion that would fail under that change (see the table in Step 3).

**Try before you call a mutant equivalent.** Write at least one test attempt for each survivor; only a mutant
that still survives a targeted test, or where you can explain why no input changes the result, counts as
equivalent. Mutants that look harmless are often killable:

- **Removed call** (`flush`, `close`, `unlock`, `clear`, a setter, a listener call): find what the call changes and
  observe it: call the method a second time, read the state afterwards, use the object from a second thread
  (with a short timeout), or `verify` the call on a mock or spy.
- **`hashCode` / arithmetic:** assert that changing each field changes the result, and that equal objects give
  equal results; for pure calculations, assert the exact value.
- **Boundary in a loop or index:** inputs whose length is exactly the limit, and limit ± 1.
- **Returned `null` / empty value that "the caller ignores":** call the method directly (same package) and assert
  its return value.
- **`NO_COVERAGE`:** the line is never run: treat it as a branch gap (5a).

Then rerun 5b once to confirm. If PIT is not configured, do not add it; instead re-check your assertions
against the Step 3 table by hand.

**Measure last.** The numbers you report must come from a run made after your last change to any test file. If
you change a test after measuring, run 5a (and 5b if configured) again.

### Step 6: Final check

- Remove scratch checklists from the test files, and check that every new test file starts with the header (rule 8).
- Run the **plain** build with **no skip flags**: `mvn -B clean test` / `./gradlew clean test`. It must end with
  `BUILD SUCCESS` and report 0 failures and 0 errors. If a checker fails (e.g. a licence header, checkstyle on
  test sources), fix the test files and run it again.
- Check that no production or build file changed (`git status` if the project is a git repository).
- Tell the user: classes tested, number of tests added, the coverage/mutation numbers from the last measurement,
  and the unreachable list from 5a.

## Templates

JUnit 5:

```java
/* <the project's licence header, copied verbatim from a production file (rule 8)> */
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
