# Deloitte JD Format Converter

Converts any PDF or DOCX Job Description into Deloitte's official branded DOCX format using **Spring Boot** (backend) + **React** (frontend) + **Groq AI** (parsing).

---

## Architecture

```
[React Frontend :3000]  →  [Spring Boot API :8080]  →  [Groq AI API]
                                       ↓
                              [Apache POI DOCX Generator]
                                       ↓
                              [Deloitte-Branded .docx]
```

---

## Setup & Run

### Prerequisites
- Java 17+
- Node.js 18+
- Maven 3.8+
- A Groq API key (free at https://console.groq.com)

---

### 1. Backend (Spring Boot)

```bash
cd backend

# Set your Groq API key
export GROQ_API_KEY=gsk_your_key_here

# Run
mvn spring-boot:run
# Server starts on http://localhost:8080
```

### 2. Frontend (React + Vite)

```bash
cd frontend
npm install
npm run dev
# Opens on http://localhost:3000
```

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/jd/preview` | Parse JD → returns JSON preview |
| POST | `/api/jd/convert` | Parse JD → returns Deloitte DOCX file |
| GET | `/api/jd/health` | Health check |

Both POST endpoints accept `multipart/form-data` with field `file` (PDF or DOCX).

---

## Deloitte JD Format Sections Generated

1. **Header Band** – Green header with breadcrumb, role title, function/service area
2. **Tagline** – "Your potential, unleashed."
3. **India Impact Intro** – Standard Deloitte intro paragraph
4. **The Team** – AI-extracted team description
5. **Your work profile** – Role intro + description
6. **Key Responsibilities** – Bulleted list (green bullets)
7. **Prospective Candidate Requirements** – Skills & qualifications
8. **Desired Qualifications** – Experience, education, certifications
9. **Location & Way of Working** – Location and hybrid info
10. **Your Role As...** – Deloitte leadership traits
11. **Footer** – Deloitte copyright line

---

## Project Structure

```
jd-converter/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/deloitte/jdconverter/
│       ├── JdConverterApplication.java       ← Spring Boot main
│       ├── config/
│       │   └── CorsConfig.java               ← CORS setup
│       ├── controller/
│       │   └── JdController.java             ← REST endpoints
│       ├── model/
│       │   └── JdData.java                   ← JD data model
│       └── service/
│           ├── FileExtractionService.java    ← PDF/DOCX text extraction
│           ├── GroqService.java              ← Groq AI parsing
│           └── DocxGenerationService.java    ← POI DOCX generation
├── frontend/
│   ├── src/
│   │   ├── App.jsx                           ← Main React component
│   │   ├── App.css                           ← Deloitte-styled CSS
│   │   └── index.css                         ← Global styles
│   ├── vite.config.js                        ← Vite + proxy config
│   └── package.json
└── README.md
```

---

## Notes

- The Vite dev server proxies `/api` → `http://localhost:8080` automatically
- For production, set `GROQ_API_KEY` as an environment variable
- Supported input: `.pdf`, `.docx`
- Output: `.docx` in Deloitte brand colours (green #86BC25, dark green #007A5E, header green #006747)
