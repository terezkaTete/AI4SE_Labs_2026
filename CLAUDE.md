# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this repo is

A student's fork of the course repo for the AI4SE (AI for Software Engineering) labs, 2026. Each week the
lecturer adds assignment specs upstream (merged in as "Merge branch 'Neltharion59:main' into main"), and the
student commits solutions next to them. There is no single application. Every week is a separate,
self-contained piece of work.

## Layout conventions

- **Assignment specs** (written by the lecturer, do not edit): `Week_NN_*/Assignments/Task_N/Task_N.md`
  (Week 05 uses `Week_05_Designing/Tasks/`, Week 04 keeps the spec beside the solution in `Task_1/Task_1.md`).
  Each spec ends with the points awarded and the required **OUTPUT**. Deliver exactly that output.
- **Solutions**: `Week_NN_*/Task_N/` (bonus: `Task_N_Bonus/`), usually a `report.md` plus scripts and results.
- **Assessments/**: the lecturer's and LLM graders' feedback on past weeks. Read it for what graders value.
- **Commit messages**: `Add Week NN Task N: <short summary>` (or `Update Week NN Task N: ...`).
  `/commit-task <week> <task>` (in `.claude/commands/`) does this and pushes.
- Repo-level Claude Code config lives in `.claude/`: the `architecture-decision` skill (Week 05),
  the `TLDR` output style (Week 08 Task 1), and slash commands.

## Week-specific architecture

**Week 03 – Prompting** (`Week_03_Prompting/Assignments/Task_N/`): text-to-SQL prompt comparison on a
restaurants SQLite dataset. `Task_2/run_prompts.py` calls `claude -p` once per question (fresh session,
tools off, default model `haiku`) and is resumable: questions already answered in `predictions/` are skipped.
`evaluate_prompts.py` scores predictions with the official loader in `data/evaluate_retrieval_predictions.py`.
Task 3 and Task 4 scripts reuse Task 2's predictions.

**Week 04 – Requirements** (`Week_04_Requirements/Task_1/`): `requirements_graph.py` is a LangGraph pipeline
(extract → categorize → consolidate → integrate → validate → review, with a review→integrate loop) over the
corpus in `data/corpus/`. Results of the extraction step are cached in `extraction_cache.json` and reused when the document set is unchanged. Run it with
`python requirements_graph.py data/corpus -o requirements.md`. Deps are in that folder's `requirements.txt`.

**Week 05 – Designing**: architecture discussions and ADRs for systems in `Tasks/data/*.txt`. These are
Markdown only. Task 3 compares runs with and without the `architecture-decision` skill.

**Week 06 – Implementation**: a RAG pipeline over `AI4SE_Playground/` (the course's playground repo, committed
here; treat it as external code and don't refactor it). The stages chain through files:
`Task_2/chunk_repo.py` (AST chunks → `chunks.json`) → `Task_3/embed_chunks.py` (local `BAAI/bge-small-en-v1.5`
embeddings → `embeddings.npz`) → `Task_4/retrieve.py` (cosine top-n, imports Task 3) → `Task_5/solve_tasks.py`
(fills the stubs listed in `Assignments/missing_code.json` and **writes the generated code into the playground
source files**, then runs its tests). Re-running Task 5 therefore changes `AI4SE_Playground/`.

**Week 08 – Dissecting**: configuring Claude Code itself (system prompt/output style, slash commands,
CLAUDE.md, subagents, skills, MCP, rules, config). Solutions may live in `.claude/` as well as `Task_N/`.

## Commands

Week 06 has its own venv (git-ignored) at `Week_06_Implementation/.venv`; install CPU-only torch first, as noted
in `Week_06_Implementation/requirements.txt`.

```bash
# Week 06 playground tests (what Task 5 runs)
cd Week_06_Implementation/AI4SE_Playground/playground && ../../.venv/bin/python -m pytest -q -p no:cacheprovider -rf
# a single test
../../.venv/bin/python -m pytest -q path/to/test_file.py::test_name

# Week 06 pipeline
python Week_06_Implementation/Task_4/retrieve.py "Return the number of line items in an Order" -n 5
python Week_06_Implementation/Task_5/solve_tasks.py --model gpt-5-mini [--skip-tests]

# Week 03
python Week_03_Prompting/Assignments/Task_2/run_prompts.py --limit 5   # quick test
python Week_03_Prompting/Assignments/Task_2/evaluate_prompts.py
```

All scripts resolve paths relative to their own file, so they can be run from any directory.

## LLM / API constraints

- Week 04 and Week 06 scripts use the school's OpenAI-compatible API. The key comes from the env var
  `SCHOOL_OPEN_AI_API_KEY` (optionally from a `.env` file), and `OPENAI_BASE_URL` is honoured. Never commit `.env`.
- Allowed models for those weeks only: gpt-6-luna, gpt-5.6-luna, gpt-5.4-nano, gpt-5-nano, gpt-5-mini,
  gpt-4.1-nano, gpt-4o-mini.
- Week 03 uses Claude Code itself (`claude -p`) instead of an API key.
