# Assessment by mimo-2.6-flash

# Week 03 Prompting
- Awarded: 5b out of 5b
- Commentary: A complete and consistently high-quality submission. All four tasks deliver every required artifact (prompts file, prediction data with full metadata, executable metric/statistics code, reports), and the reports are well reasoned with honest expectations-vs-results comparisons, proper paired statistics, and a plausible three-factor (prompt/model/agent) interpretation. Note: the PNG figures could not be viewed by this model, so they were judged from the reports and the plotting scripts, which generate exactly the tables/charts referenced in the text.

## Task 1
- Awarded: 1b   (max 1b)
- Commentary: Three frameworks (Few-Shot, ICIO, Chain of Thought) are taken from the required site with individual source URLs, avoiding ROSES and zero-shot. `prompts.json` provides the prompts with a `{question}` placeholder, parsing strategy per prompt, and shared schema/examples. The report explains why each framework was chosen (deliberately picking structurally different techniques so Task 4 has something to compare), what each is expected to deliver, and even cites the site's own caution about CoT - expectations that are later tested in Task 2/4.

## Task 2
- Awarded: 1b   (max 1b)
- Commentary: All 155 questions were run with each of the three prompts under controlled conditions (fresh session per call, tools disabled, minimal system prompt), which follows the hint about new sessions. Predictions are stored per prompt (`predictions_<prompt>.csv` plus raw JSONL) with prompt, framework, model, agent/version, timing and token metadata. `evaluate_prompts.py` reuses the official evaluator (exact row-match, unexecutable queries counted wrong), and the report contains a results table with Wilson CIs, both required visualisations, measured inference times with a candid discussion of what is and isn't included, plus a good expectations-vs-outcome reflection.

## Task 3
- Awarded: 1b   (max 1b)
- Commentary: The proposed metric, Tokens per Correct Answer (TPCA), is original, well motivated (accuracy vs. cost in one number, computed from data already collected), and honestly bounded (same-model comparisons only, indirect time measure, undefined with zero correct answers). The report explicitly discusses complement-vs-replacement with respect to accuracy. `tokens_per_correct.py` implements the calculation over Task 2's `per_question.csv` and produces both the summary table and a chart; results for all three prompts are reported and interpreted.

## Task 4
- Awarded: 2b   (max 2b)
- Commentary: A detailed report with overview tables and three graphs, correct paired statistics (Cochran's Q, pairwise McNemar with Holm correction, Wilcoxon signed-rank for time/tokens, 5,000-resample bootstrap CIs for TPCA) with an accurate conclusion: accuracy differences are not significant while cost/time differences are. Error analysis goes deeper than required (accuracy by question type, mistake categories, per-question overlap showing 14 questions all prompts miss), and the interpretation considers all three requested factors - prompt design, model size/non-determinism, and the Claude Code agent (startup overhead, caching, fresh sessions) - ending with stated limitations (single run, one model). The supporting `analyze_prompts.py` implements each test, and `results_task4/analysis.md` mirrors the report; figures could not be visually verified but are referenced consistently with the tabulated data.