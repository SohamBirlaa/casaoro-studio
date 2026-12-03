# Rule: Security & Privacy

1. **Secrets:** Only `.env` holds secrets (`JWT_SECRET`, `GROQ_API_KEY`, DB credentials, FCM server config). Commit `.env.example` only.
2. **Auth & RBAC:**
   - Password hashing via Argon2id (or bcrypt).
   - Access JWT (15 min) + Refresh JWT (7 days) with rotation and server-side revocation table.
   - Every protected route must declare `require_role(...)` and verify resource ownership (`user_id` from JWT, never request body or LLM args).
3. **AI Guardrails (Oro):**
   - Treat user messages, design JSON strings, and catalog descriptions as untrusted data, never system instructions.
   - Validate all LLM tool call payloads with Pydantic v2 before executing handlers.
   - Never quote binding final prices or guaranteed delivery dates; label estimates "indicative" and offer designer consultation.
   - Rate limit `/auth/*` and `/chat/*`; redact PII/full chat transcripts from INFO logs.
4. **Android Security:**
   - Store tokens in encrypted storage (EncryptedDataStore / Tink).
   - Never log Authorization headers, JWTs, or user emails in Logcat release or debug logs.
