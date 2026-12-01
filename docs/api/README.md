# SwasthyaPath_V1 API Documentation

## 1. Interactive OpenAPI / Swagger Endpoints
When the Spring Boot backend is running (`http://localhost:8080`):
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI 3.1 JSON**: `http://localhost:8080/api-docs`

## 2. Response Envelope Conventions
- **Success**: `ApiResponse<T>` -> `{ "success": true, "message": "...", "data": ..., "timestamp": "..." }`
- **Error**: `ApiErrorResponse` -> `{ "status": 400, "error": "Bad Request", "message": "...", "path": "...", "timestamp": "...", "errors": [...] }`

## 3. Endpoint Groups (`/api/v1`)
- **Health**: `GET /api/v1/health`
- **Auth & Users**: `POST /api/v1/auth/{register,login,refresh,logout}`, `GET /api/v1/users/me`, `GET/PATCH /api/v1/admin/users/**`
- **Specialties**: `GET /api/v1/specialties`, `GET /api/v1/specialties/{id}`, `GET /api/v1/specialties/slug/{slug}`
- **Facilities**: `GET /api/v1/facilities`, `GET /api/v1/facilities/me`, `GET /api/v1/facilities/{id}`, `POST/PUT /api/v1/facilities/**`, `GET/POST/DELETE /api/v1/facilities/{id}/providers/**`, `PATCH /api/v1/facilities/{id}/verification`
- **Providers & Discovery**: `POST/PUT/GET /api/v1/providers/me`, `GET /api/v1/providers/{id}`, `PATCH /api/v1/providers/{id}/verification`, `GET /api/v1/discovery/providers`
- **Availability & Appointments**: `POST/GET /api/v1/availability/**`, `POST /api/v1/appointments`, `GET /api/v1/appointments/{me,facility/{facilityId},{id}}`, `POST /api/v1/appointments/{id}/{cancel,reschedule}`, `PATCH /api/v1/appointments/{id}/status`
- **Documents**: `POST/GET /api/v1/documents`, `GET /api/v1/documents/{id}`, `GET /api/v1/documents/{id}/download`, `DELETE /api/v1/documents/{id}`
- **Notifications**: `GET /api/v1/notifications`, `GET /api/v1/notifications/unread-count`, `POST /api/v1/notifications/{id}/read`
- **Journey**: `GET /api/v1/journey/facilities/{facilityId}`, `GET /api/v1/journey/appointments/{appointmentId}`
- **AI Assistance**: `GET /api/v1/ai/status`, `POST /api/v1/ai/{search-assist,explain-specialty,platform-help}`
