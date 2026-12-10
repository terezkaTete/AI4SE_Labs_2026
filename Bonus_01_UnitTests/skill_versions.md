<!-- Created by Claude Code (model: claude-opus-5-5) -->
# Bonus 01: skill versions

The skill `java-unit-test-generation` writes unit tests for a Java project. The current version is in
`.claude/skills/java-unit-test-generation/`, and a full copy of every version is in `skill_versions/`.

**How I measured:** I deleted all existing tests from commons-csv, asked a model to write new ones with the
skill, and ran `generate_reports.py`. The score is branch coverage + mutation score (max 200).

## Results

| Version | Model | Tests | Branch coverage | Mutation score | Score |
|---|---|---|---|---|---|
| Original tests (baseline) | written by people | 1626 | 98.12% | 95.46% | 193.58 |
| v1 | Sonnet | 287 | build failed | build failed | **0** |
| v2 | Sonnet | 225 | 99.01% | 95.46% | **194.47** |
| v2 | Haiku | 317 | 97.68% | 96.11% | 193.79 |

Detailed numbers, the generated tests and the logs of each run are in `results/`.

## v1

[Full skill](skill_versions/v1/java-unit-test-generation/SKILL.md)

A step-by-step guide: read the class, list every branch, write tests with exact assertions, run them, then
check coverage and mutation results and fill the gaps. It includes a small script that lists what the tests miss.

**Result: 0.** The tests themselves were good (194.04 when fixed by hand), but the files were missing the licence
header that this project requires, so the build failed and nothing was measured. The skill had told the model to
skip that check during its own runs, so it never noticed. The model also skipped mutation testing.

## v2

[Full skill](skill_versions/v2/java-unit-test-generation/SKILL.md)

Changes:
- every test file copies the project's licence header;
- the final check runs the normal build, with nothing skipped;
- mutation testing is required, not optional;
- extra advice for testing parsers (this improved the `Lexer` tests).

**Result: 194.47 with Sonnet**, better than the original tests with far fewer of them. **With Haiku: 193.79**,
also above the baseline. Haiku caught more mutants than Sonnet but stopped too early on branch coverage.

**Ideas for the next version:** make the model keep working until every missed branch is covered or clearly
unreachable, and push harder on the mutants that survive.
