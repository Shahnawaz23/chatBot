# 🤖 Gemini AI Chatbot

A full-stack AI-powered chatbot application using **Google Gemini API**, built with **Spring Boot** (Backend) and **React** (Frontend).

## ✨ Features

- 💬 Real-time chat with Google Gemini AI
- 🎨 Modern and responsive UI
- ⚡ Fast and efficient API calls
- 🔒 CORS-enabled for secure communication
- 📱 Mobile-friendly design

## 🛠️ Tech Stack

### Backend
- Java 17
- Spring Boot 3.2
- Spring WebFlux
- Gson
- Maven

### Frontend
- React 18
- Axios
- Lucide React Icons
- CSS3

## 📋 Prerequisites

- Java 17+
- Maven 3.6+
- Node.js 16+
- Google Gemini API Key

## 🚀 Quick Start

### 1. Clone Repository
```bash
git clone https://github.com/Shahnawaz23/chatBot.git
cd chatBot
```

### 2. Backend Setup
```bash
cd chatBotBE

# Create application.properties from template
cp src/main/resources/application-template.properties src/main/resources/application.properties

# Add your Gemini API key in application.properties
# gemini.api.key=YOUR_ACTUAL_KEY

# Run backend
mvn spring-boot:run
```

Backend: `http://localhost:8080`

### 3. Frontend Setup
```bash
cd chatbot-fe

# Install dependencies
npm install

# Start server
npm start
```

Frontend: `http://localhost:3000`

## 🔑 Get Gemini API Key

1. Visit [Google AI Studio](https://aistudio.google.com/app/apikey)
2. Sign in
3. Create API Key
4. Copy to `application.properties`

## 🧪 API Testing
```bash
# Health check
curl http://localhost:8080/api/chat/health

# Test Gemini
curl http://localhost:8080/api/chat/test-gemini

# Send message
curl -X POST http://localhost:8080/api/chat/message \
  -H "Content-Type: application/json" \
  -d '{"message": "What is AI?"}'
```

## 📁 Project Structure
```
chatBot/
├── chatBotBE/              # Spring Boot Backend
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       └── resources/
│   └── pom.xml
└── chatbot-fe/             # React Frontend
    ├── src/
    │   ├── components/
    │   └── services/
    └── package.json
```

## 👨‍💻 Author

**Shahnawaz**
- GitHub: [@Shahnawaz23](https://github.com/Shahnawaz23)

## 📝 License

MIT License

---

⭐ Star this repo if you find it helpful!