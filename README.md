# Dost: a Spring AI chatbot

A small chatbot built with **Spring AI 2.1** and **Spring Boot 4.2**.

- Say **"Hello"** → it greets you back
- Ask **"What is Java?"** → it explains in simple words
- Ask **"What's the news today?"** → it fetches real headlines (Google News RSS, no extra key needed)
- Ask **"What is today's date?"** → it reads the real clock
- It **remembers** the conversation in the same browser tab

## Requirements

- Java 25 (latest LTS)
- Maven 3.9+ (or just open the folder in IntelliJ IDEA)
- An OpenAI API key (see "Free option" below to run without one)

## Run it

1. Set your API key as an environment variable

   Windows (PowerShell):
   ```powershell
   $env:OPENAI_API_KEY="sk-..."
   ```
   Mac / Linux:
   ```bash
   export OPENAI_API_KEY=sk-...
   ```

2. Start the app from the project folder
   ```bash
   mvn spring-boot:run
   ```
   (In IntelliJ: set `OPENAI_API_KEY` in the Run Configuration → Environment variables, then run `ChatbotApplication`.)

3. Open **http://localhost:8080** and start chatting.

You can also call the API directly:
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"test-1","message":"What is Java?"}'
```

## Project structure

```
src/main/java/com/example/chatbot/
├── ChatbotApplication.java        starts Spring Boot
├── config/ChatConfig.java         builds the ChatClient: rules + memory + tools
├── controller/ChatController.java POST /api/chat  (JSON in, JSON out)
├── service/ChatService.java       calls the AI for one message
└── tools/
    ├── DateTimeTools.java         @Tool: current date and time
    ├── NewsTools.java             @Tool: top headlines + news search
    ├── RssParser.java             reads the RSS XML (plain Java)
    └── NewsItem.java              one headline (record)
src/main/resources/
├── application.properties         API key, model name, timezone
└── static/index.html              the chat page
```

## How a message flows

Browser → `ChatController` → `ChatService` → `ChatClient` (+ session memory + tools) → OpenAI
→ the model may call `getTopHeadlines()` / `searchNews()` / `getCurrentDateTime()` → final answer → browser.

## Free option: run with Ollama (no API key)

1. Install Ollama from https://ollama.com and run `ollama pull llama3.2`
2. In `pom.xml` replace `spring-ai-starter-model-openai` with `spring-ai-starter-model-ollama`
3. In `application.properties` replace the two `spring.ai.openai...` lines with:
   ```properties
   spring.ai.ollama.base-url=http://localhost:11434
   spring.ai.ollama.chat.model=llama3.2
   ```
Nothing in the Java code changes. Use a model that supports tool calling (llama3.2, qwen2.5) so the news and date tools work.

## Notes

- Conversations are kept in memory (`InMemorySessionRepository`): they're lost when the app restarts.
  For a real app, use `spring-ai-starter-model-session-jdbc` with a database.
- Never put your API key in code or commit it to Git.
- Run the tests with `mvn test`.

- <img width="1026" height="875" alt="image" src="https://github.com/user-attachments/assets/14244f6e-96a6-4e43-851f-3a322c0227ee" />

