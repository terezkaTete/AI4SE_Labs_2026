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
