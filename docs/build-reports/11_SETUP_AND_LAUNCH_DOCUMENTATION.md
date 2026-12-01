# Build Report 11: Setup and Launch Documentation (Markdown & PDF)

## 1. Phase information
- **Phase number:** 11
- **Phase name:** Setup and Launch Documentation (Markdown & PDF)
- **Date of execution:** 2026-12-01
- **Completion status:** COMPLETE

## 2. Objective
Create a comprehensive, developer-friendly Setup and Launch Guide in both editable Markdown (`docs/guides/SwasthyaPath_Setup_and_Launch_Guide_V1.md`) and formatted PDF (`docs/guides/SwasthyaPath_Setup_and_Launch_Guide_V1.pdf`) so any developer cloning the repository can independently configure, build, run, and verify SwasthyaPath_V1.

## 3. Implemented functionality
- Authored `docs/guides/SwasthyaPath_Setup_and_Launch_Guide_V1.md` covering Sections A–N:
  - **A. Project Overview** (purpose, components, architecture diagram, exact repo tree)
  - **B. Prerequisites** (Git, JDK 21 LTS, Maven 3.9+, Node.js 20+/npm, PostgreSQL 16/18, optional Python 3.11+, note on no Docker/mvnw)
  - **C. Clone the Repository** (`git clone`, `git pull`, local branch note)
  - **D. Environment Configuration** (`.env.example`, `frontend/.env.example`, mandatory vs. optional variables, `FLYWAY_ENABLED=true` requirement)
  - **E. Database Setup** (PostgreSQL startup, `CREATE DATABASE swasthyapath_dev`, Flyway V1–V5 migrations, verification SQL)
  - **F. Backend Setup and Launch** (`mvn -f backend/pom.xml clean test`, `spring-boot:run`, port `8080`, health & Swagger UI endpoints)
  - **G. Frontend Setup and Launch** (`npm --prefix frontend install`, `build`, `lint`, `dev` on port `5173`, Vite proxy)
  - **H. AI Service (Optional)** (optional FastAPI setup on port `8090`, graceful backend fallback when disabled)
  - **I. Complete Application Startup Sequence** (4-terminal startup order)
  - **J. Testing and Verification** (automated vs. manual end-to-end verification steps)
  - **K. Troubleshooting** (JDK, Maven, PostgreSQL, Flyway, ports, CORS, auth, AI fallback)
  - **L. Developer Workflow** (branching, pre-commit checks, `.gitignore` protections)
  - **M. Security and Responsible Development** (synthetic data only, no secrets, non-diagnostic boundaries)
  - **N. Quick-Start Reference Checklist**
- Generated `docs/guides/SwasthyaPath_Setup_and_Launch_Guide_V1.pdf` (13 pages, 493,194 bytes) from the Markdown source via headless Google Chrome (`--print-to-pdf`).

## 4. Files changed
- **Created:** `docs/guides/SwasthyaPath_Setup_and_Launch_Guide_V1.md`
- **Created:** `docs/guides/SwasthyaPath_Setup_and_Launch_Guide_V1.pdf`
- **Created:** `docs/build-reports/11_SETUP_AND_LAUNCH_DOCUMENTATION.md`
- **Modified:** `docs/DEVELOPMENT_TRACKER.md`

## 5. Architecture decisions
- Used a deterministic Node.js Markdown-to-HTML converter + headless Google Chrome (`--print-to-pdf`) to generate the PDF from `SwasthyaPath_Setup_and_Launch_Guide_V1.md` without adding any npm/Maven dependencies to the application.

## 6. Dependencies
- None added, removed, or upgraded in `backend/`, `frontend/`, or `ai-service/`.

## 7. Database changes
- None (documentation-only phase).

## 8. API changes
- None (documentation-only phase).

## 9. Testing
- **PDF Generation Command:** `node ".../scratch/generate_pdf.mjs"` -> Exit code `0`, generated `493194` bytes.
- **PDF Visual & Text Validation:** Inspected all 13 pages of `docs/guides/SwasthyaPath_Setup_and_Launch_Guide_V1.pdf` via `read_file`. Confirmed clean cover page, clickable Table of Contents, readable code blocks, tables, callouts, headers, footers, and `Page 2 of 13` – `Page 13 of 13` numbering.
- **Repository Fact-Check:** Verified `.env.example`, `frontend/.env.example`, `application.yml`, `application-dev.yml`, `vite.config.ts`, `pom.xml`, `package.json`, and `git branch` before writing.
- **Application Tests:** No application code changed; prior `mvn -f backend/pom.xml clean test` (28/28 passing) and `npm --prefix frontend run build` + `lint` (0 errors) remain current.

## 10. Known issues
- No remote Git URL is configured in the local `.git` repository yet, so `<repository-url>` and `<default-branch>` are documented as placeholders.
- Python (`python`/`uvicorn`) is not installed on the current Windows host, so `ai-service/` setup commands were verified against `ai-service/README.md` and `requirements.txt` rather than executed live.

## 11. Security considerations
- Verified no real secrets, passwords, tokens, or private keys appear in either the Markdown or PDF guide.
- Emphasized `FLYWAY_ENABLED=true` / `DB_PASSWORD` local configuration, synthetic-data-only usage, and pre-production security/compliance requirements.

## 12. Next phase dependencies
- Future developers can follow `docs/guides/SwasthyaPath_Setup_and_Launch_Guide_V1.pdf` (or `.md`) to set up PostgreSQL, backend, frontend, and optional AI service from a fresh clone.

## 13. Final status
- **Setup & Launch Markdown Guide (`SwasthyaPath_Setup_and_Launch_Guide_V1.md`):** `COMPLETE`
- **Setup & Launch PDF Guide (`SwasthyaPath_Setup_and_Launch_Guide_V1.pdf`):** `COMPLETE`
