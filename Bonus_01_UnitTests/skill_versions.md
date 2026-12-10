<!-- Created by Claude Code (model: claude-opus-5-5) -->
# Bonus 01: skill versions

Skill: `.claude/skills/java-unit-test-generation/`. Each version was tested by deleting the tests in commons-csv,
letting a model write new ones with the skill, and running `generate_reports.py`. Score = branch coverage + mutation score.

| Version | Model | Branch coverage | Mutation score | Score |
|---|---|---|---|---|
| Original tests | people | 98.12% | 95.46% | 193.58 |
| [v1](skill_versions/v1/java-unit-test-generation/SKILL.md) | Sonnet | build failed | build failed | 0 |
| [v2](skill_versions/v2/java-unit-test-generation/SKILL.md) | Sonnet | 99.01% | 95.46% | 194.47 |
| [v2](skill_versions/v2/java-unit-test-generation/SKILL.md) | Haiku | 97.68% | 96.11% | 193.79 |
| [v3](skill_versions/v3/java-unit-test-generation/SKILL.md) | Sonnet | 99.01% | 96.32% | **195.33** |
| [v3](skill_versions/v3/java-unit-test-generation/SKILL.md) | Haiku | 99.12% | 95.89% | **195.01** |

- **v1:** step-by-step guide to writing tests. Failed because test files lacked the required licence header.
- **v2:** adds the licence header, a full final build and mandatory mutation testing.
- **v3:** the model must finish every missed branch and try harder on surviving mutants.

Details of each run are in `results/`.
