# Assessment by laguna-s-2.1

## Week 04 Requirements — Task 1
- Awarded: 5b out of 5b
- Commentary: Gurova's `requirements_graph.py` is a mature, well-structured LangGraph agentic network that cleanly separates extraction, consolidation, cross-area integration, deterministic validation, and LLM review into distinct nodes, with three deterministic nodes (load_corpus, validate, render) and five LLM-invoking nodes spread across three distinct models (gpt-5-nano, gpt-5-mini, gpt-6-luna). The feedback loop (integrate → validate → review → conditional edge back to integrate) is genuine, with requirement keys kept stable across rounds via EditPlan operations so reviewer comments stay valid. All five ANS and all nine OS requirements are addressed; the generated `requirements.md` (138 requirements, 11 blacklisted, 555/555 candidates traced) and the detailed `REPORT.md` demonstrate the design works as intended. The only minor caveat is the non-deterministic LLM output noted by the student, but the deterministic checks preserve the guarantees (coverage, traceability, IDs). All 14/14 requirements met (5 ANS + 9 OS).

| SPEC | IS_MET | POINTS | COMMENTARY |
|---|---|---|---|
| ANS1. At least 3 agentic (LLM-invoking) nodes | Yes | 0.4 | |
| ANS2. At least 1 deterministic (non-AI) node | Yes | 0.4 | |
| ANS3. At least 1 feedback loop | Yes | 0.4 | |
| ANS4. At least 3 different LLM models | Yes | 0.4 | |
| ANS5. Implemented in Python's LangGraph framework | Yes | 0.4 | |
| OS1. Single structured document | Yes | 0.33 | |
| OS2. Unique identification of each requirement | Yes | 0.33 | |
| OS3. No (semantically) duplicate requirements | Yes | 0.33 | |
| OS4. Tracing - for each requirement, from which input documents was it derived? | Yes | 0.33 | |
| OS5. Each requirement should have a short descriptive name and a paragraph-long explanation | Yes | 0.33 | |
| OS6. Each requirement should have assigned its priority; priority scale should be explained in the document | Yes | 0.33 | |
| OS7. Consistency across requirements - consistent language and vocabulary, no semantically contradictive/conflicting requirements | Yes | 0.33 | |
| OS8. Completeness - Make sure not to ignore requirements from the input documents | Yes | 0.33 | |
| OS9. Blacklist - if an identified requirement is discarded because it is confiting, or nonsensical, it should also be recorded in separate section with explanation why it was discarded | Yes | 0.33 | |

### Evidence for each met requirement

- **ANS1** — `requirements_graph.py:299` (`extract`), `:347` (`categorize`), `:390` (`consolidate_areas`), `:473` (`integrate`), `:645` (`review`) — five nodes each build a model via the `llm()` factory at `:210` and invoke it with `model.invoke(...)` (calls at `:307`, `:349`, `:392`, `:475`, `:647`), giving five distinct agentic (LLM-invoking) nodes, well over the required three.

- **ANS2** — `requirements_graph.py:269` (`load_corpus`), `:574` (`validate`), `:669` (`render`) — these nodes perform only local file I/O, regex validation, and Markdown assembly with no LLM invocation, providing three deterministic (non-AI) nodes.

- **ANS3** — `requirements_graph.py:663-666` (`route_after_review`), `:774` (`g.add_conditional_edges("review", route_after_review, {...})`) — after `review`, the conditional edge routes to `integrate` when not approved (and under `--max-rounds`), forming a back edge from `review` to `integrate` that closes the feedback loop `integrate → validate → review → integrate` with issue resolution in `integrate`.

- **ANS4** — `requirements_graph.py:46-52` (`MODELS` dict) — defines three distinct model identifiers: `gpt-5-nano` (extract), `gpt-5-mini` (categorize/consolidate/integrate), and `gpt-6-luna` (review), all of which are in the allowed list from `Task_1.md`.

- **ANS5** — `requirements_graph.py:30` (`from langgraph.graph import END, StateGraph`), `:762` (`g = StateGraph(State)`), `:766` (`g.add_node(name, fn)`), `:768-773` (`g.add_edge(...)`), `:774` (`g.add_conditional_edges`), `:776` (`return g.compile()`) — implements the network entirely in LangGraph's `StateGraph` with typed state and a compiled graph.

- **OS1** — `requirements_graph.py:669-757` (`render`) — a single deterministic function assembles one Markdown document from a fixed list of sections (priority scale `:693`, glossary `:699`, overview `:703`, requirements `:710`, blacklist `:729`, traceability matrix `:739`, refinement log `:743`, open issues `:750`) and writes it to one output path at `:755` (`Path(state["output_path"]).write_text(...)`).

- **OS2** — `requirements_graph.py:680` (`"id": f"REQ-{i:03d}"`) assigns deterministic, unique `REQ-###` IDs to every requirement in `render`; the blacklist uses `D-{i:03d}` at `:736`; requirement keys `R###` (via `next_key` at `:262`) stay stable across loop rounds so IDs are traceable and unique.

- **OS3** — `requirements_graph.py:417-420` (intra-area merges in `consolidate_areas`), `:500-507` (cross-area merges in `integrate`), `:594-599` (duplicate-name detection in `validate`), `:618` (duplicate criterion in `REVIEW_PROMPT`) plus the `EXTRACT_PROMPT` instruction at `:290` not to deduplicate against other documents, all of which prevent semantically duplicate requirements from surfacing.

- **OS4** — `requirements_graph.py:119` (`candidate_ids` field records the IDs of ALL candidates each requirement derives from), `:679` (in `render` maps candidate IDs to source documents), `:727` (``*Sources:*`` line per requirement), and `:739-742` (Section 6 traceability matrix mapping each input document to its requirements) — for each requirement the originating input documents are derived and rendered.

- **OS5** — `requirements_graph.py:114-115` (`name`, `description` fields), `:54-62` (`STYLE_RULES` requiring a short Title Case name of max ~8 words and a "The system shall …" paragraph of 3-6 sentences), `:590-593` (`validate` enforces a minimum word count and the "The system shall" prefix); the rendered document shows every requirement with its name and full paragraph.

- **OS6** — `requirements_graph.py:34-42` (`PRIORITY_SCALE` defining the MoSCoW scale and its meaning), `:117` (`priority` field on `Requirement`), `:118` (`priority_rationale`), injected into prompts at `:393` and `:493`, and rendered in Section 1 (`:693-698`) with per-priority counts; each requirement shows its priority and rationale.

- **OS7** — `requirements_graph.py:347` (`categorize` builds the canonical glossary), `:54-62` and `:55-62` (`STYLE_RULES` mandate glossary-only vocabulary), `:246-259` (`glossary_overlaps`) and `:600-606` (synonym detection in `validate`), plus conflict resolution criteria in `consolidate_areas` (`:371-372`) and `integrate` (`:468`) and `review` (`:619`) keep terminology consistent and flag contradictions.

- **OS8** — `requirements_graph.py:286-291` (`EXTRACT_PROMPT` says "Be exhaustive: do not skip requirements"), `:358-360` (`categorize` safety net routes unassigned candidates to `FALLBACK_AREA`), `:581-583` (`validate` flags any uncovered candidate), and `:626` (`review` checks completeness against the full candidate list) — together ensuring no candidate is silently dropped.

- **OS9** — `requirements_graph.py:70-74` (`BLACKLIST_RULES`: only conflict/nonsensical/not-software items, with conflicts naming the winning requirement), `:122-126` (`Discarded` schema with `name`, `kind`, `reason`, `candidate_ids`), and `:729-738` (Section 5 renders the blacklisted items in a table with name, kind, reason, and source documents).
