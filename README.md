# 🦸 Community Hero — Hyperlocal Problem Solver

> AI-powered civic tech platform enabling citizens to report, verify, and track hyperlocal community issues.

![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.6-6DB33F?style=flat-square&logo=spring-boot)
![React](https://img.shields.io/badge/React-19-61DAFB?style=flat-square&logo=react)
![Gemini](https://img.shields.io/badge/Gemini_AI-2.0_Flash-4285F4?style=flat-square&logo=google)
![Cloud Run](https://img.shields.io/badge/Cloud_Run-Serverless-4285F4?style=flat-square&logo=google-cloud)

---

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    React + Vite Frontend                 │
│  ┌──────────┐ ┌──────────────┐ ┌───────────┐ ┌────────┐│
│  │ Map View │ │ Report Form  │ │  Upvote   │ │Dashboard││
│  │ (Leaflet)│ │ (Multipart)  │ │  Module   │ │(Charts)││
│  └──────────┘ └──────────────┘ └───────────┘ └────────┘│
└────────────────────────┬────────────────────────────────┘
                         │ REST API
┌────────────────────────▼────────────────────────────────┐
│               Spring Boot 3 Backend                      │
│  ┌────────────────┐ ┌──────────────┐ ┌────────────────┐ │
│  │ IssueController│ │GeminiService │ │FileStorageService│
│  │ DashboardCtrl  │ │(genai SDK)   │ │(Google Cloud    │
│  │ GeminiCtrl     │ │              │ │ Storage)        │
│  └────────────────┘ └──────┬───────┘ └────────────────┘ │
└──────────────────────────────────────────────────────────┘
                              │
                    ┌─────────▼─────────┐
                    │   Google Gemini    │
                    │   (Multimodal AI)  │
                    └───────────────────┘
```

## Features

- 🗺️ **Interactive Map** — Leaflet with dark CARTO tiles, marker clustering, click-to-report
- 📸 **Media-Rich Reporting** — Drag-and-drop image upload (up to 3), multipart/form-data
- 🤖 **AI Analysis** — Gemini 2.0 Flash auto-categorizes issues, assigns priority, recommends department
- 👥 **Community Verification** — Upvote/verify system with auto-verification at 5+ votes
- 📊 **Impact Dashboard** — Animated counters, category bar charts, monthly trend lines, activity feed
- ☁️ **Cloud-Native** — GCS file storage, Cloud SQL ready, multi-stage Docker, Cloud Run deployment

---

## Quick Start

### Prerequisites

- Java 21+ (JDK)
- Node.js 18+
- Maven 3.9+
- (Optional) `GEMINI_API_KEY` from [Google AI Studio](https://aistudio.google.com/)

### 1. Frontend (Dev Server)

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at `http://localhost:5173` with API proxy to `http://localhost:8080`.

### 2. Backend (Spring Boot)

```bash
cd backend

# Optional: set Gemini API key
export GEMINI_API_KEY=your_key_here

mvn spring-boot:run
```

Backend runs at `http://localhost:8080` with H2 in-memory database.

- H2 Console: `http://localhost:8080/h2-console`
- Health Check: `http://localhost:8080/actuator/health`

### 3. Docker (Unified Build)

```bash
docker build -t community-hero .
docker run -p 8080:8080 -e GEMINI_API_KEY=your_key community-hero
```

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/issues` | Create issue (multipart/form-data) |
| `GET` | `/api/issues` | List issues (filter by category/status) |
| `GET` | `/api/issues/{id}` | Get single issue |
| `GET` | `/api/issues/bounds` | Issues within map bounds |
| `POST` | `/api/issues/{id}/upvote` | Upvote an issue |
| `PATCH` | `/api/issues/{id}/status` | Update issue status |
| `GET` | `/api/dashboard/metrics` | Dashboard metrics |
| `POST` | `/api/gemini/analyze` | Standalone AI analysis |

---

## Deployment to Google Cloud Run

### 1. Create GCS Bucket

```bash
gsutil mb -l us-central1 gs://community-hero-uploads
gsutil iam ch allUsers:objectViewer gs://community-hero-uploads
```

### 2. Store API Key in Secret Manager

```bash
echo -n "YOUR_GEMINI_API_KEY" | gcloud secrets create gemini-api-key --data-file=-
```

### 3. Deploy via Cloud Build

```bash
gcloud builds submit --config=cloudbuild.yaml \
  --substitutions=_GEMINI_API_KEY=projects/PROJECT_ID/secrets/gemini-api-key/versions/latest,_GCS_BUCKET_NAME=community-hero-uploads
```

### 4. Or deploy the service.yaml directly

```bash
# Replace PROJECT_ID in service.yaml first
gcloud run services replace service.yaml --region=us-central1
```

---

## Project Structure

```
Vibe2Ship_Community_Hero/
├── frontend/                      # React + Vite
│   ├── src/
│   │   ├── components/
│   │   │   ├── Map/               # MapView, MapMarker
│   │   │   ├── IssueForm/         # ReportForm (multipart upload)
│   │   │   ├── Verification/      # UpvoteModule
│   │   │   ├── Dashboard/         # Chart styles
│   │   │   └── Layout/            # Sidebar, Notifications
│   │   ├── context/               # AppContext (global state)
│   │   ├── pages/                 # MapPage, DashboardPage
│   │   ├── services/              # apiClient, issueService
│   │   └── styles/                # Design system CSS
│   └── vite.config.js
│
├── backend/                       # Spring Boot 3
│   └── src/main/java/com/communityhero/
│       ├── config/                # CORS, Gemini, GCS configs
│       ├── controller/            # Issue, Gemini, Dashboard
│       ├── service/               # Business logic + AI
│       ├── model/                 # JPA entities + enums
│       ├── dto/                   # Request/Response DTOs
│       └── repository/            # JPA repositories
│
├── Dockerfile                     # Multi-stage build
├── cloudbuild.yaml                # CI/CD pipeline
├── service.yaml                   # Cloud Run definition
└── README.md
```

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React 19, Vite, Leaflet, Recharts, Axios, Lucide Icons |
| Backend | Java 21, Spring Boot 3.3, Spring Data JPA, Lombok |
| AI | Google Gemini 2.0 Flash (`com.google.genai` SDK) |
| Storage | Google Cloud Storage (images), H2/PostgreSQL (data) |
| Infra | Docker (distroless), Cloud Run, Cloud Build, Artifact Registry |

---

## 👤 Author

**Vibe2Ship Project**
Dhruv Padiya- Task: Community-Hero

## License

MIT © Vibe2Ship
