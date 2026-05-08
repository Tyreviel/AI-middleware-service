# AI Middleware Service

A robust Spring Boot middleware bridge that connects users to Large Language Models (LLMs) via OpenRouter. This service provides a centralized layer for personality management, conversation history, and safety safeguards.

## 🚀 Features

- **Personality Management**: Choose between different AI personalities (Helper, Pirate, Coder, Philosopher), each with unique system prompts.
- **Resilient Connectivity**: Built-in **Spring Retry** with exponential backoff for handling transient API failures (429s, 5xx).
- **Session-based History**: In-memory tracking of conversation context per session.
- **Safety Safeguards**: Pre-processing layer to filter and block unsafe or forbidden content.
- **Modern Chat UI**: A sleek, dark-themed Single Page Application (SPA) served directly at the root (`/`).
- **Interactive Documentation**: Fully documented API using **SpringDoc OpenAPI** (Swagger UI).
- **Secure Configuration**: Support for `.env` files to keep API keys out of the codebase.

## 🛠 Tech Stack

- **Language**: Kotlin 2.2.x
- **Framework**: Spring Boot 4.0.x (Web, AOP, Retry)
- **API Communication**: Spring RestClient
- **Documentation**: SpringDoc OpenAPI v2
- **Testing**: JUnit 5, MockMvc, MockitoBean

## 📋 Prerequisites

- **Java 24** or higher.
- An **OpenRouter API Key** (get one at [openrouter.ai](https://openrouter.ai/)).

## ⚙️ Setup & Installation

1. **Clone the repository**:
   ```bash
   git clone <your-repo-url>
   cd AI-middleware-service
   ```

2. **Configure your API Key**:
   Create a `.env` file in the root directory:
   ```env
   OPENROUTER_API_KEY=your_sk_or_v1_key_here
   ```

3. **Run the application**:
   ```bash
   ./gradlew bootRun
   ```

4. **Access the service**:
   - **Chat UI**: [http://localhost:8082/](http://localhost:8082/)
   - **Swagger UI**: [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html)

## 📡 API Endpoints

### `POST /api/v1/chat`
Sends a message to the AI.
- **Body**: 
  ```json
  {
    "question": "How do I build a bridge?",
    "personality": "coder",
    "sessionId": "user-session-1"
  }
  ```

### `GET /api/v1/history/{sessionId}`
Retrieves the recent chat history for a specific session.

## 🛡 Security & Safety

This service is configured to never commit sensitive keys. The `.env` file is ignored by Git, and the application uses type-safe `@ConfigurationProperties` to manage settings.
