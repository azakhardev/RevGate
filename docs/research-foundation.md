# Research Foundations

RevGate is developed as part of a bachelor's thesis whose goal is to design, implement, and evaluate an LLM-based code review tool that developers can adapt to their needs. Its design is primarily based on the five core studies listed in the thesis assignment. Supporting studies fill in topics the core studies do not cover.

## Core Literature

| Study | What It Examines | Role in RevGate |
| --- | --- | --- |
| **[Aðalsteinsson et al. (2025)](https://doi.org/10.1109/ESEM64174.2025.00013)** — _Rethinking Code Review Workflows with LLM Assistance_ | Field study and experiment at WirelessCar comparing AI-led and on-demand review | Workflow integration and trigger modes |
| **[Alami et al. (2025)](https://doi.org/10.1145/3721127)** — _Accountability in Code Review_ | Interviews and focus groups on what drives accountability and how LLMs affect it | Human role and final approval |
| **[Goldman et al. (2025)](https://arxiv.org/abs/2510.05450)** — _What Types of Code Review Comments Do Developers Most Frequently Resolve?_ | Taxonomy of review comments and their resolution rates | Focus areas, comment categories, and telemetry |
| **[Lu et al. (2023)](https://arxiv.org/abs/2308.11148)** — _LLaMA-Reviewer_ | Parameter-efficient fine-tuning of an open LLM for code review tasks | Model strategy and support for local models |
| **[Tantithamthavorn et al. (2026)](https://arxiv.org/abs/2601.01129)** — _RovoDev Code Reviewer_ | Large-scale production deployment at Atlassian without fine-tuning | Worker pipeline, quality filtering, and evaluation metrics |

## From Findings to Design Decisions

| Research Finding | Design Decision in RevGate |
| --- | --- |
| **Preferred workflow depends on context** (Aðalsteinsson et al.) — AI-led review was generally preferred, especially for large or unfamiliar PRs, but preferences varied and some participants warned about over-reliance. | Support both automatic and on-demand (human-first) review, configurable per repository. |
| **Reviewers lack context and switch tasks often** (Aðalsteinsson et al.) — Their prototypes used retrieval-augmented generation (RAG) over code and requirements. | Post results directly in the GitHub PR and add project guidelines to the prompt. RevGate starts without a RAG pipeline to limit MVP scope, not because RAG is ineffective. |
| **One cannot be accountable to an LLM** (Alami et al.) — LLM-assisted review disrupts the reciprocal, collective accountability of peer review. | Final approval always stays with a human; auto-approval is out of scope. |
| **Comment type affects resolution** (Goldman et al.) — Resolution rates were 43.3% for readability, 41.9% for bugs, 36.2% for maintainability, and 28.6% for design. | Configurable focus areas; telemetry reports resolution rate per category using this taxonomy. |
| **Fine-tuning a small open model is viable** (Lu et al.) — A 6.7B LLaMA model matched existing code-review-focused models while training less than 1% of its parameters. | RevGate does not train models, but the `LlmProvider` adapter allows local, including fine-tuned, models via Ollama. |
| **Review works without fine-tuning** (Tantithamthavorn et al.) — 38.7% of RovoDev comments led to code changes, compared to 44.45% of human comments. | Use configurable prompts with general-purpose models; treat these rates as a realistic reference for evaluation. |
| **Review guidelines matter most in prompts** (Tantithamthavorn et al.) — Removing them reduced localization alignment with human comments by 5 percentage points; other context had minimal impact. | Repository `.md` guidelines and `JSONB` configuration guidelines are mandatory prompt inputs. |
| **Actionability filtering matters more than factual checking** (Tantithamthavorn et al.) — The actionability check improved alignment with human comments by 15–20 percentage points; the LLM-based factual check was expensive and had minimal impact. | Two-stage quality gate in `apps/worker` that prioritizes actionability; an extra LLM call for factual checking is optional. |
| **Yes/no checks instead of scores** (Tantithamthavorn et al.) — RovoDev avoids score thresholds because choosing them is subjective. | The configurable confidence threshold is RevGate's own design choice, motivated by user control; its benefit must be shown in the evaluation. |

## Supporting Studies

| Research Finding | Design Decision in RevGate |
| --- | --- |
| **Uncontrolled bot comments create noise** ([Wessel et al., 2022](https://doi.org/10.1007/s10664-022-10130-9)) | ON/OFF toggles per repository, mute/pause controls, and ignore patterns. |
| **Hunk-level > file-level feedback** ([Sun et al.](https://arxiv.org/abs/2508.18771)) — Hunk-level comments were addressed in 6.5–19.2% of cases vs. 0.9–4.2% for file-level (human comments: 60%). | Default to concise hunk-level inline comments with GitHub code suggestion blocks. |
| **Most tools re-review the full diff** ([Sun et al.](https://arxiv.org/abs/2508.18771)) — Reviewed commits are hard to trace, so full base-to-head diffs are reviewed on every run. | Track `last_reviewed_commit_sha` per PR to review only new changes on `synchronize` events. |
| **AI-only review performs worse than review involving humans** ([Chowdhury et al., 2026](https://arxiv.org/abs/2604.03196)) — Merge rate was 45.20% for AI-only review, 68.37% for human-only, and 67.99% for human-led mixed review. | Position RevGate as an assistant, never as an unmonitored replacement for human review. |

> **Note:** Resolution and addressing rates come from different datasets and definitions, so they are not directly comparable across studies.
