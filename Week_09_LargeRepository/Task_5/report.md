<!-- Created by Claude Code (model: claude-opus-5-5) -->
# Week 09 Task 5: Rating the four setups

Each answer was rated 0–10 against the original answers in `data/answers/`. The reasons are in
[`ratings.json`](ratings.json).

| Setup | Q1 | Q2 | Q3 | Q4 | **Score /40** | Tokens | Time | Cost |
|---|---|---|---|---|---|---|---|---|
| basic | 8 | 9 | 6 | 9 | **32** | 792k | 115 s | $1.06 |
| rude | 9 | 8 | 7 | 10 | **34** | 1,594k | 209 s | $3.97 |
| agents_md | 8 | 9 | 8 | 8 | **33** | 937k | 94 s | $0.99 |
| agents_md + grep | 6 | 7 | 4 | 8 | **25** | 464k | 67 s | $0.85 |

**Best overall: agents_md.** It scored almost as high as the rude run for a quarter of the cost. It was
also the only setup to give the reference fix for Q3 (change the source and rebuild). The AGENTS.md files
led it straight to the right code.

**rude** scored highest, but only because it was a second pass over its own answer in the same session,
where it corrected its earlier mistakes. It cost 4× as much.

**grep** was the cheapest but the worst. It saw only the lines its searches matched, so it guessed. In Q3
it recommended a `customCSS` setting that nothing in the code reads.
