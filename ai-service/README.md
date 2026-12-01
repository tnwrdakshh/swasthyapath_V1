# SwasthyaPath AI Navigation Assistance Service

A standalone, stateless Python (FastAPI) microservice providing constrained healthcare navigation assistance for **SwasthyaPath_V1**.

## Architectural Boundaries
- Called **only** by the Spring Boot backend (`com.swasthyapath.ai`).
- Has **zero direct access** to PostgreSQL or any production patient/provider database.
- Does **not** diagnose diseases, prescribe medication, recommend treatment, invent providers, invent qualifications, or confirm bookings.
- Returns structured JSON suggestions that the Spring Boot backend independently validates against PostgreSQL records.

## Running Locally
```bash
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8090
```
