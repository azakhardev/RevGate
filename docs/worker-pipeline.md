# AI Worker Pipeline (`apps/worker`)

The worker processes review jobs asynchronously from Redis using a multi-stage pipeline designed to minimize noise, prevent secret leaks, and maximize actionable feedback[cite: 1].

## Pipeline Stages

1. **Task Ingestion & Rate Limiting:** Consumes JSON payloads from Redis, enforces concurrency limits, and respects per-PR mute/rate-limit rules[cite: 1].
2. **Context Assembly:**
   - Fetches the PR diff (ideally incremental delta from `last_reviewed_commit_sha` on `synchronize` events) and PR metadata[cite: 1].
   - Reads repository `.md` guideline indexes and merges them with the resolved `JSONB` config[cite: 1].
   - Optionally resolves external references (Jira, Confluence, API docs) via Tool Calling / MCP when configured[cite: 1].
3. **Local DLP Filter (Secret Sanitization):** Scans the diff locally (regex / secret patterns) for API keys, JWTs, database credentials, and internal IPs, replacing matches with placeholders (e.g., `[REDACTED_API_KEY]`) **before** any text leaves the host[cite: 1].
4. **LLM Inference (Adapter Pattern):** Calls the configured provider (`OpenAiProvider`, `AnthropicProvider`, `OllamaProvider`) through a unified `LlmProvider` interface[cite: 1]. Outputs structured JSON containing comment text, file/line position, category, justification, and confidence score[cite: 1].
5. **Two-Stage Quality & Noise Filter:**
   - Discards findings below the configured confidence threshold.
   - Verifies **factual correctness** against the actual diff and **actionability** (prioritizing concrete code suggestions)[cite: 1].
   - Suppresses generic "LGTM!" or vague complaints when no real issue exists[cite: 1].
6. **Publishing & Telemetry:** Posts hunk-level inline comments/suggestions via Octokit and sends token usage, latency, and outcome status back to `apps/core`[cite: 1].
