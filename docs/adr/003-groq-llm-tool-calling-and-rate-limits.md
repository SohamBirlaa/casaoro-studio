# ADR-003: Oro AI Agent Tool Calling on Groq Free Tier

**Status:** Accepted  
**Date:** 2026-12-03  
**Context:** Oro ("the CasaOro design concierge") must greet customers in brand voice, capture 9 requirement fields conversationally, query catalog & design context, check real slots, book designer calls, and stream responses—using Groq's OpenAI-compatible API (`GROQ_API_KEY`, `GROQ_MODEL`) within free-tier constraints.

## Decision
1. **SDK & Protocol:** Use official `groq==1.7.0` (`AsyncGroq`) calling `client.chat.completions.create(..., tools=..., tool_choice="auto", stream=True)` and streaming to Android via FastAPI `EventSourceResponse`.
2. **Model Selection (`GROQ_MODEL` env var):**
   - Primary default: `llama-3.3-70b-versatile` (supports tool calling + parallel tool calls + JSON mode; Context7-verified Free Plan limits: ~`30 RPM`, `1,000 RPD`, `100,000 TPD`).
   - Automatic fallback model (`GROQ_FALLBACK_MODEL`): `llama-3.1-8b-instant` (supports tool calling + parallel tool calls; Free Plan limits: ~`30 RPM`, `14,400 RPD`, `500,000 TPD`).
   - Note: `openai/gpt-oss-20b` / `openai/gpt-oss-120b` (`30 RPM`, `1K RPD`, `8K TPM`, `200K TPD`) remain drop-in alternatives via `GROQ_MODEL`, though `gpt-oss-*` has `8K TPM` and does not support parallel tool calling (`Parallel Tool Use: No`).
3. **Free-Tier Resilience & Token Budget:**
   - **Compact Context:** Cap system prompt + 6 Pydantic-derived tool schemas under `~1,800` tokens; trim conversation history to the most recent `12` messages plus a compact structured state block of already-captured `leads` fields so requests never breach `8K TPM`.
   - **Retries & Backoff:** On Groq `RateLimitError` (`429`) or transient `5xx`, read `retry-after` / `x-ratelimit-reset-tokens` headers, sleep with bounded exponential jitter (max 2 retries, `<= 4s` total), then fall back to `GROQ_FALLBACK_MODEL`.
   - **Catalog Caching:** Cache category/style summaries in-process (TTL 5 min) to keep `get_catalog_suggestions` fast and concise (`<= 4` items returned to model).
   - **Graceful Degradation:** If both primary and fallback models hit daily `TPD`/`RPD` or timeout, persist the user's message, return a warm fallback response directing the user to the direct **Book Consultation** sheet or WhatsApp `+91-9990984545`, and emit SSE `done`.
4. **Tool Guardrails:**
   - Every tool argument JSON is parsed and validated through Pydantic v2 models (`SaveRequirementsArgs`, `CatalogQueryArgs`, `DesignSummaryArgs`, `SlotRangeArgs`, `BookCallArgs`, `EscalateArgs`).
   - `user_id` is **never** a tool parameter; it is injected from the verified JWT dependency in FastAPI.
   - System prompt treats user messages, saved design titles, and catalog descriptions as untrusted data.

## Consequences
- **Positive:** Sub-2s first-token latency on Groq LPU inference, zero vendor lock-in (OpenAI-compatible schema), and predictable behavior under Free Plan `RPM`/`TPM`/`TPD` caps.
- **Negative:** Multi-turn eval suites (20+ conversations) consume `~40K–60K` tokens per full run; CI should mock `AsyncGroq` for PR unit tests and run live Groq evals in a gated manual/nightly job.
