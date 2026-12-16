# Assessment by human lecturer

# Week 03 Prompting
- Awarded: 5b out of 5b
- Commentary: Breakdown below

## Task 1
- Awarded: 1b
- Commentary: I appreciate going beyong simple frameworks that organize the prompt into sections; note that you can combine few-shot with any prompt; for CoT, look up think tags - that is another interesting way to prompt the LLM to reason

## Task 2
- Awarded: 1b
- Commentary: I love the boxplot for inference time with the outliers (you can extra detail to such plots by making a violin plot around them); note that ICIO failed at forcing empty result set at line 67

## Task 3
- Awarded: 1b
- Commentary: it is a nice metric for production environments; I like the inclusion of output tokens in the visualisation - one final detail that would make it better is exact number in both the input and the output section

## Task 4
- Awarded: 2b
- Commentary: I really love the detail here (accuracy vs. time; breakdown by question type; mistake kinds); the tests seem to be properly done; it is good to test normality first and base on the result use either parametric or non-parametric tests for difference significance

# Week 04 Requirements
- Awarded: 5b out of 5b
- Commentary: Breakdown below

## Task 1
- Awarded: 5b
- Commentary: report is very nice and detailed, I especially appreciate the versions/lessons learned and limitations, plus model choice reasoning; chunking is nice; extraction cache is a nice idea; parallelism is cool (provided that our provider allows that); careful about TEXT_SUFFIXES - what if in another corpus there are files with more extensions?; EditPlan is a cool idea in this context; the output document also has great extra features - inverse traceability (source document -> all inferred requirements), glossary, priority reasoning, honesty about LLM use, open issues; several students implemented interesting extensive features into the network, yours stands out particularly with the versioning in the report (identified problem, implemented solution, repeat)
- Breakdown:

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

# Week 05 Designing
- Awarded: 5b out of 5b
- Commentary: Breakdown below

## Task 1
- Awarded: 1.5b
- Commentary: I like the initial requirements analysis - per-area grouping and open questions are great foundations; good that the assumptions are explicitly formulated - this enables easy tracing if any of them turns out to be wrong; an alternative would be to leave those questions open or to represent the architecture as a decision tree; the discussion is very nicely detailed; I appreciate the deep dive into the very specific chatbot functionality

## Task 2
- Awarded: 1.5b
- Commentary: iterations are great; cool that you made 9(!); fantastic that you structurized the decision rationale like you did, that definitely stands out; the extra GDPR document is a cool idea; notethat for the chatbot, it would be interesting (in practice necessary) to explore EU AI Act compliance, which makes it super difficult to deploy LLM-based systems in EU area - for example, your LLM choices would be very limited, and you would need to audit the system very attentively; even the industry does not yet properly cope with it yet (and silently ignores many items of EU AI Act, hoping they will change before anyone practically enforces them)

## Task 3
- Awarded: 2b
- Commentary: nice, very explicit structing of the process in the skill; careful about the remark about assumed team size - it should serve only as example, in other projects there may be different important aspects, examples sometimes tend to prevent the LLM from 'thinking' in other directions; a skill replicating the initial session's outputs with less effort from user is basically what we wanted to achieve; for some, skill yielded even better results, but that differs case-to-case; cool that you provide a whole package of extra supplementary materials to the skill; skills can be refined if the quality is not satisfactory; the habit of storing completed (complex) tasks/sessions as skills and reusing them can help you create your own personal toolbox you can rely on

# Week 06 Implementation
- Awarded: 6b out of 5b
- Commentary: Breakdown below

## Task 1
- Awarded: 0.5b
- Commentary: CLI commands are the most reasonable option here, so nice; .git removal is a thoughtful extra step

## Task 2
- Awarded: 1b
- Commentary: AST aware chunking is a very fitting choice here; you went extra by handling each code unit specifically, that is super cool-> it possibly enables 'stratified' retrieval - for each query, we'd retrieve e.g. 2 module records, 3 class records, 5 method records etc.; however, you do not consider non-code files and how to handle them; handling non-code files might also give you a strategy to consider for a question not postulated in you report - what to do about huge chunks? do we need to do something about them or are they okay? 

## Task 3
- Awarded: 2b
- Commentary: using an embedder model is exactly what we hoped to see here; you again went an extra mile by comparing the embedder models, very cool; the comparison metric is debatable - you aimed for chunks from target class/tests, however such a thing is easily performed by deterministic code analysis, whereas similarity-based vector retrieval enables providing seemingly irrelevant code that may help enforce repository-level consistency; validity of your metric depends on what purpose/question it serves - if we want to optimize vector-based retrieval to be as close as possible to results of deterministic analysis, then this is great, but if we want to retrieve chunks that would not be found deterministically to enrich and vary the context the LLM works, then this metric defeats such purpose; npz is a nice choice (better than plain JSON), but actually trying out a vector database would have been more interesting

## Task 4
- Awarded: 0.5b
- Commentary: cosine for vector similarity is the default, but usually also the best, so nice; cool that you highlight the need for same model - I consider this a no-brainer, but it might not be obvious to everyone, so I appreciate the explicitness about this

## Task 5
- Awarded: 1b
- Commentary: nice that the pipeline worked for most cases; great that you not only identify the failing cases, but also qualities of the pipeline that cause them

## Bonus 1
- Awarded: 1b
- Commentary: great remarks, deterministic dependency retrieval would be certainly more exact than embeddings; embeddings serve better as 'fuzzy' context, I consider their possible upside to be that they try to enforce some repository-level consistency; tracking link chunks and the feedback loop are a nice touch; great that you discuss budget awareness - especially combo of huge repository and high-level function (that eventually spans to entire repository with its dependencies) might break such pipeline

# Week 08 Dissecting
- Awarded: 6b out of 5b
- Commentary: task 3 - note that you can also ask it in prompt to create agents.md if you want it to be read by other harnesses; task 8 - hope the rule creation and its invocation were in separate sessions; task 10 - cool visualisation, nice that your workplace uses Mistral - is that a local deployment, perhaps motivated by it being open-weight and transparent about its data, and potential best compliance with EU AI Act? Also nice that you cross-check complex tasks across models - would love to hear how orchestrate that, cautionary tale: I had multiple models review and modify a paper submission I was preparing - for whatever reason, it cut off each referenced paper title in half, so everyone had thought I fully generated the content and that the references were hallucinated

## Task 1 - System prompt
- Awarded: 0.5b

## Task 2 - Slash command
- Awarded: 0.5b

## Task 3 - AGENTS.md
- Awarded: 0.5b

## Task 4 - Profile / mode
- Awarded: 0.5b

## Task 5 - Skill
- Awarded: 0.5b

## Task 6 - Subagents
- Awarded: 0.5b

## Task 7 - MCP tools
- Awarded: 0.5b

## Task 8 - Rules
- Awarded: 0.5b

## Task 9 - Stored configuration
- Awarded: 1b

## Task 10 - Bonus: typical LLM workflow
- Awarded: 1b
