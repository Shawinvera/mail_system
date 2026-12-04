# AI Career Assistant Feature

## Overview

The AI Career Assistant is now integrated into your MailFlow application. This powerful feature helps job seekers create tailored, professional cover letters based on their actual CV and specific job descriptions—eliminating the need to use separate AI tools or manually write cover letters from scratch.

## ✨ Key Features

### 1. **Upload Your CV Once**
- Upload a PDF or DOCX version of your CV
- Text extraction happens automatically using Apache PDFBox (PDF) and Apache POI (DOCX)
- Your CV is securely stored and reused for all future cover letter generations
- Supports CVs up to 5 MB in size

### 2. **Paste Job Descriptions**
- Simply paste the full job description from any job posting
- Provide the company name and position title
- The AI analyzes the requirements and matches them against your CV

### 3. **AI-Powered Generation**
- Uses OpenAI GPT models (gpt-4o-mini by default, gpt-4o for premium quality)
- **Never invents qualifications** — only uses what's in your actual CV
- Matches your real experience, skills, and achievements to the job requirements
- Generates professional 300-400 word cover letters
- Highlights relevant technical skills, projects, and certifications

### 4. **Review, Edit & Export**
- Preview the generated cover letter
- Edit the content directly in the browser
- Save your edits for future reference
- Copy to clipboard with one click
- View all previously generated cover letters

### 5. **History Management**
- All cover letters are saved automatically
- View, edit, and delete previous cover letters
- Each letter is linked to the specific job and company

## 🚀 How to Use

### Step 1: Get OpenAI API Key

1. Visit [https://platform.openai.com/api-keys](https://platform.openai.com/api-keys)
2. Sign up or log in
3. Create a new API key
4. Copy and save the key securely

### Step 2: Configure Backend

**Option A: Environment Variable (Recommended for production)**

**Windows PowerShell:**
```powershell
$env:OPENAI_API_KEY="sk-proj-your-actual-key-here"
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY="sk-proj-your-actual-key-here"
```

**Option B: Configuration File (For development)**

Edit `backend/src/main/resources/application.yml`:

```yaml
openai:
  api-key: sk-proj-your-actual-key-here
  model: gpt-4o-mini  # or gpt-4o for higher quality
```

⚠️ **Important:** Add `application.yml` to `.gitignore` or use environment variables to avoid committing your API key.

### Step 3: Start the Application

**Backend:**
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

**Frontend:**
```bash
npm install
npm start
```

### Step 4: Use the Feature

1. Open `http://localhost:4200` in your browser
2. Click **"AI Career Assistant"** in the sidebar (purple gradient button)
3. **Upload your CV** (PDF or DOCX)
4. **Paste the job description**, company name, and position
5. Click **"Generate Cover Letter"**
6. **Review and edit** the generated letter
7. **Copy to clipboard** or save for later

## 🏗️ Technical Architecture

### Backend (Spring Boot)

**New Entities:**
- `CvProfile` — Stores extracted CV text per session
- `CoverLetter` — Stores generated cover letters with metadata

**New Services:**
- `CvTextExtractor` — Extracts plain text from PDF/DOCX files
- `AiCoverLetterService` — Communicates with OpenAI API
- `CareerAssistantService` — Orchestrates CV and cover letter operations

**New REST Endpoints:**
```
POST   /api/career-assistant/cv                  - Upload CV
GET    /api/career-assistant/cv                  - Get CV profile
POST   /api/career-assistant/cover-letters       - Generate cover letter
GET    /api/career-assistant/cover-letters       - List all cover letters
GET    /api/career-assistant/cover-letters/{id}  - Get specific cover letter
PUT    /api/career-assistant/cover-letters/{id}  - Update cover letter
DELETE /api/career-assistant/cover-letters/{id}  - Delete cover letter
```

**Dependencies Added:**
- `org.apache.pdfbox:pdfbox:3.0.3` — PDF text extraction
- `org.apache.poi:poi-ooxml:5.3.0` — DOCX text extraction
- `com.theokanning.openai-gpt3-java:service:0.18.2` — OpenAI Java client

### Frontend (Angular)

**New Component:**
- `CareerAssistantComponent` — Standalone component with 3-step wizard UI

**Updated Service:**
- `EmailService` — Added session management and career assistant API methods

**UI Integration:**
- New sidebar navigation item with purple gradient styling
- Conditional rendering in main content area
- Responsive cards and forms

## 💰 Pricing

Using the OpenAI API incurs costs based on token usage:

| Model | Approx. Cost per Cover Letter |
|-------|-------------------------------|
| gpt-4o-mini (default) | $0.01 - $0.02 |
| gpt-4o | $0.05 - $0.10 |

Actual costs depend on CV length and job description length. Check current pricing: [https://openai.com/pricing](https://openai.com/pricing)

## 🔐 Security & Privacy

- **Session-based storage**: Each user session gets a unique ID stored in `localStorage`
- **No authentication**: Current implementation doesn't require user accounts
- **API key security**: Store keys in environment variables, never commit to git
- **Data retention**: CV and cover letters persist in the database per session
- **File validation**: Only PDF and DOCX files are accepted, with 5 MB size limit

### Production Recommendations:
1. Add user authentication and link CVs/letters to user accounts
2. Implement rate limiting on API endpoints
3. Use environment variables for all secrets
4. Consider adding Redis for session management
5. Add HTTPS/TLS encryption
6. Implement GDPR-compliant data deletion
7. Add monitoring and logging for API usage

## 🐛 Troubleshooting

### "OpenAI API is not configured"
**Cause:** API key is missing or invalid  
**Solution:** Set `OPENAI_API_KEY` environment variable and restart backend

### "Could not extract text from this PDF"
**Cause:** PDF contains scanned images instead of text  
**Solution:** Use OCR to convert to text-based PDF, or export to DOCX

### "Failed to upload CV"
**Cause:** File too large, wrong format, or backend not running  
**Solution:** 
- Check file is under 5 MB
- Ensure it's PDF or DOCX format
- Verify backend is running on `http://localhost:8080`

### CORS Errors
**Cause:** Frontend running on different port  
**Solution:** Update `WebConfig.java` to allow your frontend URL

### "No CV found for this session"
**Cause:** Session expired or CV not uploaded  
**Solution:** Upload your CV again (it only takes a few seconds)

## 📝 Future Enhancements

- [ ] Export cover letter as PDF
- [ ] Export cover letter as DOCX (formatted)
- [ ] Multiple CV profiles (e.g., technical CV vs. managerial CV)
- [ ] Job application tracking integration
- [ ] Email integration to send cover letters directly
- [ ] LinkedIn profile import
- [ ] Industry-specific prompt templates
- [ ] A/B testing of different cover letter styles
- [ ] Analytics dashboard (success rates, common skills)
- [ ] Browser extension for one-click generation from job sites

## 📚 API Documentation

### Upload CV
```http
POST /api/career-assistant/cv
Content-Type: multipart/form-data
X-Session-Id: <uuid>

Body: file=cv.pdf
```

### Generate Cover Letter
```http
POST /api/career-assistant/cover-letters
Content-Type: application/json
X-Session-Id: <uuid>

{
  "company": "Google",
  "position": "Senior Software Engineer",
  "jobDescription": "Full job description text here..."
}
```

## 🤝 Contributing

This feature is part of the MailFlow project. To contribute:

1. Follow the existing code style and patterns
2. Add tests for new functionality
3. Update documentation
4. Submit a pull request with a clear description

## 📄 License

This feature is part of MailFlow and inherits the project's license.

---

**Questions?** Check the main README or open an issue in the repository.
