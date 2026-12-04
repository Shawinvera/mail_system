# AI Career Assistant - Setup Guide

## Overview

The AI Career Assistant is integrated into your MailFlow application. It helps you generate tailored cover letters based on your CV and job descriptions using OpenAI's GPT models.

## Features

1. **Upload Your CV** (PDF or DOCX) - Upload once, reuse for all applications
2. **Paste Job Descriptions** - Provide company name, position title, and full job description
3. **AI-Powered Cover Letter Generation** - Tailored to your actual CV qualifications
4. **Review & Edit** - Edit the generated cover letter before using it
5. **History** - View and reuse previously generated cover letters
6. **Export** - Copy to clipboard or download (future feature)

## Setup Instructions

### 1. Get an OpenAI API Key

1. Go to [https://platform.openai.com/api-keys](https://platform.openai.com/api-keys)
2. Sign up or log in
3. Create a new API key
4. Copy the key (you won't be able to see it again)

### 2. Configure the Backend

#### Option A: Environment Variable (Recommended)

Set the `OPENAI_API_KEY` environment variable:

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="your-actual-api-key-here"
```

**Windows (Command Prompt):**
```cmd
set OPENAI_API_KEY=your-actual-api-key-here
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY="your-actual-api-key-here"
```

#### Option B: Configuration File

Edit `backend/src/main/resources/application.yml`:

```yaml
openai:
  api-key: sk-proj-your-actual-key-here
  model: gpt-4o-mini  # or gpt-4o for better quality
```

**⚠️ Warning:** Do not commit your API key to version control!

### 3. Build and Run

#### Backend (Spring Boot)

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

#### Frontend (Angular)

```bash
npm install
npm start
```

The frontend will start on `http://localhost:4200`

### 4. Access the Feature

1. Open your browser to `http://localhost:4200`
2. Click **"AI Career Assistant"** in the sidebar
3. Upload your CV (PDF or DOCX)
4. Paste a job description and generate a cover letter

## How It Works

### CV Upload & Storage

- When you upload a CV, the backend extracts text using Apache PDFBox (PDF) or Apache POI (DOCX)
- The extracted text is stored in the database, keyed by your session ID
- You only need to upload once; it's reused for all future cover letters

### Cover Letter Generation

The system:

1. Retrieves your CV text from the database
2. Sends your CV and the job description to OpenAI's GPT model
3. Uses a carefully crafted prompt that:
   - **Never invents qualifications** not present in your CV
   - Matches your actual experience and skills to the job requirements
   - Highlights relevant achievements and technical skills
   - Produces a professional 300-400 word cover letter

### Data Storage

- **CV Profile**: Stored per session (one CV per user session)
- **Cover Letters**: All generated cover letters are saved and can be viewed/edited later
- **Session ID**: Generated automatically and stored in `localStorage`

## Costs

Using the OpenAI API incurs costs based on usage:

- **gpt-4o-mini** (default): ~$0.01-0.02 per cover letter
- **gpt-4o**: ~$0.05-0.10 per cover letter (higher quality)

Check current pricing at [https://openai.com/pricing](https://openai.com/pricing)

## Troubleshooting

### "OpenAI API is not configured"

**Solution:** Ensure `OPENAI_API_KEY` is set correctly and restart the backend.

### "Could not extract text from this PDF"

**Solution:** Your PDF may be image-based (scanned). Convert it to a text-based PDF or use DOCX instead.

### "Failed to upload CV"

**Solution:** 
- Check file size (max 5 MB)
- Ensure file is PDF or DOCX format
- Verify the backend is running

### CORS Errors

**Solution:** The backend is configured to allow `http://localhost:4200`. If you're running on a different port, update `WebConfig.java`:

```java
@Override
public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/api/**")
            .allowedOrigins("http://localhost:4200", "http://localhost:YOUR_PORT")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH")
            .allowCredentials(false);
}
```

## Security Notes

- **Never commit your OpenAI API key** to version control
- Use environment variables for production deployments
- Consider rate limiting if exposing this publicly
- The current implementation uses session-based storage (not user accounts)
- In production, integrate with a real authentication system

## Future Enhancements

- [ ] Export cover letter as PDF or DOCX
- [ ] Multiple CV profiles (different CVs for different job types)
- [ ] Job application tracking integration
- [ ] Email integration to send cover letters directly
- [ ] Fine-tuned prompt engineering for specific industries
- [ ] User authentication and persistent accounts

## Support

For issues or questions:
1. Check the backend logs: `backend/logs/`
2. Check browser console for frontend errors
3. Verify OpenAI API key is valid and has credits

---

**Built with:**
- Spring Boot 3.5.6
- Angular 22.2
- OpenAI GPT-4o-mini
- Apache PDFBox & Apache POI
