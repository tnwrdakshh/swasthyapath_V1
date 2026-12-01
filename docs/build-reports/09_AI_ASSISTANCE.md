# Build Report 09: Separate AI Navigation Assistance Service

## 1. Overview
This report documents the implementation of Phase 09 for **SwasthyaPath_V1**, delivering a decoupled Python FastAPI AI navigation microservice (`ai-service/`) and the Spring Boot backend integration module (`com.swasthyapath.ai`), plus the React frontend Search Assistant (`/assistant`).

---

## 2. Service Architecture
```text
React Frontend (/assistant)
   -> Spring Boot Backend (/api/v1/ai/*) [Source of Truth, Safety Validator, DiscoveryService]
      -> Separate Python FastAPI Service (ai-service/app/main.py) [Stateless, No DB access]
```
- The Spring Boot backend remains the sole source of truth and performs all provider searches (`DiscoveryService`) and specialty lookups (`SpecialtyRepository`).
- The AI service has zero direct access to PostgreSQL or patient/appointment records.
- If `swasthyapath.ai.enabled=false` (default when no AI credentials/service are configured), the backend gracefully falls back to deterministic backend search and official specialty descriptions without failing.

---

## 3. Endpoints & Request/Response Formats

### 3.1 Spring Boot Endpoints (`/api/v1/ai`)
- `GET /api/v1/ai/status`: Reports `enabled`, `configured`, `reachable`, and `fallbackMode`.
- `POST /api/v1/ai/search-assist`: Accepts `{ query, city? }`. Returns `{ aiGenerated, aiStatus, emergencyDetected, emergencyGuidance, explanation, disclaimer, appliedFilters, providers }`.
- `POST /api/v1/ai/explain-specialty`: Accepts `{ specialtySlug }`. Returns `{ specialtyName, specialtySlug, officialDescription, aiGenerated, aiStatus, plainLanguageSummary, commonReasonsToVisit, disclaimer }`.
- `POST /api/v1/ai/platform-help`: Accepts `{ question }`. Returns `{ topic, guidanceSteps, disclaimer }`.

### 3.2 Separate AI Microservice Endpoints (`ai-service/app/main.py`)
- `GET /health`
- `POST /v1/assist/structure-search` (authenticated via optional `X-AI-API-Key`)
- `POST /v1/assist/explain-specialty` (authenticated via optional `X-AI-API-Key`)

---

## 4. Data Boundaries, Safety Restrictions & Failure Handling
1. **Data Minimization**: `AiSafetyValidator.sanitizeForExternalAi(...)` strips email addresses (`[EMAIL_REDACTED]`) and phone numbers (`[PHONE_REDACTED]`) before forwarding any text to the external AI service.
2. **Reviewed Emergency Guidance**: `AiSafetyValidator.detectEmergency(...)` intercepts urgent symptom keywords (e.g., `chest pain`, `difficulty breathing`, `unconscious`, `severe bleeding`) prior to calling the AI service and returns reviewed emergency escalation guidance directing users to India Emergency Services (`112`) / Ambulance (`108`) or the nearest emergency department.
3. **Untrusted Output Validation**:
   - Suggested specialty slugs must exist in `SpecialtyRepository`.
   - Outputs containing diagnostic or prescriptive patterns (e.g., `you have`, `diagnosed with`, `prescribe`, `take <n>mg`, `recommended treatment`) are rejected (`INVALID_AI_RESPONSE_FALLBACK`).
   - AI cannot create/confirm bookings, alter verification statuses, or invent providers/qualifications/slots.
4. **Failure Handling**: Connection errors, timeouts, or missing credentials fall back cleanly to `AI_UNAVAILABLE_FALLBACK` or `DISABLED_BACKEND_FALLBACK`, returning verified backend records.

---

## 5. Verification & Test Results
1. **Backend Integration Tests**:
   - Command: `mvn -f backend/pom.xml test`
   - Result: **28 tests run, 0 failures, 0 errors, 0 skipped**.
   - `AiIntegrationTests`:
     - `testMissingCredentialsGracefulFallback`: Confirmed `/api/v1/ai/status` reports `fallbackMode: true` and `/api/v1/ai/search-assist` returns `DISABLED_BACKEND_FALLBACK` with grounded `VERIFIED` backend providers.
     - `testEmergencyGuidanceTrigger`: Confirmed urgent keywords return `emergencyDetected: true` with `112` guidance.
     - `testValidAiSearchGroundedInBackendRecords`: Mocked `AiServiceClient` and verified grounded `DiscoveryService` results.
     - `testInvalidAiResponseRejected`: Verified fabricated specialty slugs and diagnostic/prescriptive claims trigger `INVALID_AI_RESPONSE_FALLBACK`.
     - `testAiServiceFailureFallback`: Verified service failure falls back cleanly to `AI_UNAVAILABLE_FALLBACK` without a 500 error.
     - `testDataMinimizationAndHelpEndpoints`: Verified PII redaction and `/explain-specialty` + `/platform-help` responses.
2. **Frontend Build & Lint**:
   - `npm --prefix frontend run build` (`tsc -b && vite build`): **Passed** (52 modules, 0 errors).
   - `npm --prefix frontend run lint` (`oxlint`): **Passed with 0 errors** (9 warnings).

---

## 6. Known Limitations
- Python (`python`/`uvicorn`) is not installed in the current Windows host environment, so `ai-service/app/main.py` was not executed as a live local process; Spring Boot integration tests verified the HTTP client boundary using `@MockitoBean` and the fallback paths.
- Keyword/rule-based structuring in `ai-service` can be swapped for an LLM provider behind the same FastAPI contract when API credentials are provisioned.
