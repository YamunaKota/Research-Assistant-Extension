# Research Assistant (Chrome Extension + Spring Boot Backend)

Research Assistant is a two-part project:

- A **Chrome Extension** side panel UI for selecting web page text, getting AI summaries, and saving quick notes.
- A **Spring Boot backend** that calls the **Google Gemini API** and returns generated responses.

This setup keeps extension UI logic lightweight while the backend handles AI API calls securely using an environment variable.

## Project Structure

```text
research-assistant-extension-project/
	backend/                    # Spring Boot API server
		src/main/java/com/research/researchassistant/
			ResearchAssistantApplication.java
			ResearchController.java
			ResearchService.java
			ResearchRequest.java
			GeminiResponse.java
		src/main/resources/
			application.properties
		pom.xml

	extension/                  # Chrome extension (Manifest v3)
		manifest.json
		background.js
		sidepanel.html
		sidepanel.css
		sidepanel.js
```

## How It Works

1. You select text on any web page.
2. In the extension side panel, click **Summarize**.
3. The extension sends selected text to the backend endpoint:
	 - `POST http://localhost:8080/api/research/process`
4. The backend builds a prompt and calls Gemini.
5. Gemini response text is parsed and returned to the extension.
6. The side panel displays formatted output.

## Tech Stack

- **Backend:** Java 17, Spring Boot 3.2.5, Web + WebFlux, Maven, Lombok
- **Extension:** Chrome Extension Manifest v3, HTML/CSS/JavaScript
- **AI Provider:** Google Gemini API (`gemini-flash-latest` endpoint)

## Prerequisites

Install the following:

- Java 17+
- Maven 3.9+ (or use `mvnw` / `mvnw.cmd`)
- Google Chrome (or Chromium-based browser with extension support)
- Gemini API key

## Environment Configuration

The backend expects this environment variable:

- `GEMINI_API` = your Gemini API key

`backend/src/main/resources/application.properties` already maps it:

```properties
spring.application.name=research-assistant
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent?key=
gemini.api.key=${GEMINI_API}
```

### Set API Key (PowerShell)

```powershell
$env:GEMINI_API="YOUR_API_KEY"
```

For persistent setup:

```powershell
[System.Environment]::SetEnvironmentVariable("GEMINI_API", "YOUR_API_KEY", "User")
```

Restart terminal/VS Code after setting persistent environment variables.

## Run the Backend

From project root:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Expected base URL:

- `http://localhost:8080`

Health/test endpoint:

- `GET /api/research/test` returns `API Working`

## Load the Chrome Extension (Development)

1. Open Chrome and go to `chrome://extensions/`
2. Enable **Developer mode**
3. Click **Load unpacked**
4. Select the `extension/` folder
5. Pin the extension for quick access

When the backend is running, open any page, select text, then use the extension side panel to summarize it.

## API Reference

### `POST /api/research/process`

Request body:

```json
{
	"content": "Your selected text here",
	"operation": "summarize"
}
```

Response:

- `200 OK` with plain text summary.

### `GET /api/research/test`

Response:

```text
API Working
```

## Notes Feature (Extension)

- Notes are saved in local browser storage (`chrome.storage.local`).
- Notes are restored when the side panel is reopened.

## Development Commands

Run tests:

```powershell
cd backend
.\mvnw.cmd test
```

Package app:

```powershell
cd backend
.\mvnw.cmd clean package
```

## Troubleshooting

### 1. `API Error: 500` or backend parsing errors

- Confirm `GEMINI_API` is set and valid.
- Check backend console logs for response parsing issues.

### 2. Extension shows CORS/network errors

- Ensure backend is running on `http://localhost:8080`.
- Confirm extension `manifest.json` host permission includes localhost.

### 3. Nothing happens on summarize

- Make sure text is selected before clicking **Summarize**.
- Reload the extension after any frontend file changes.

### 4. Java/Maven issues

- Verify `java -version` shows Java 17+.
- Use wrapper command (`mvnw.cmd`) to avoid local Maven mismatch.

