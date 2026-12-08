
# ✨ AstroGuide

**Your Personal Vedic Astrology Companion**

AstroGuide is a full-stack astrology application that generates Vedic birth charts, planetary positions, astrological interpretations, and personalized life predictions using birth details. It also features an AI-powered astrologer chat experience.

## 🚀 Features

- **Birth Profile Management** – Create, save, update, and manage birth profiles.
- **Vedic Birth Chart Generation** – Generate birth charts using date, time, and place of birth.
- **Planetary Calculations** – Calculate planetary positions using Swiss Ephemeris and Lahiri Ayanamsa.
- **Nakshatra Analysis** – Calculate nakshatra details for planetary positions.
- **North Indian Kundli** – Visualize birth charts in the traditional North Indian format.
- **Astrological Interpretations** – Explore interpretations across different areas of life.
- **Life Predictions** – Generate structured predictions based on birth-chart information.
- **AI Astrologer Chat** – Ask astrology-related questions through an AI-powered chat interface.
- **Chat History** – Save, revisit, and delete previous conversations.
- **Google Authentication** – Secure login using Google OAuth 2.0.
- **JWT Authentication** – Secure access to protected backend APIs.
- **Persistent Storage** – Store user profiles, birth details, and chat history in PostgreSQL.
- **Database Migrations** – Manage database schema using Flyway.

## 🛠️ Tech Stack

### Backend
- Java 24
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- Spring AI
- Google Gemini API
- PostgreSQL
- Flyway
- Swiss Ephemeris
- Maven

### Frontend
- React
- TypeScript
- Vite
- CSS

### Authentication & Security
- Google OAuth 2.0
- JWT
- Spring Security
- CORS and CSRF protection

## 🏗️ Architecture

```text
           React + TypeScript
                   |
                   | REST API
                   |
             Spring Boot
                   |
        +----------+----------+
        |          |          |
        v          v          v
    PostgreSQL  Gemini AI  Swiss Ephemeris
        |
      Flyway
```

## 📁 Project Structure

```text
astroguide/
│
├── frontend/                    # React + TypeScript frontend
│   ├── src/
│   │   ├── components/          # UI components
│   │   ├── App.tsx
│   │   └── Dashboard.tsx
│   └── package.json
│
├── src/
│   ├── main/
│   │   ├── java/com/astroguide/backend/
│   │   │   ├── ai/              # AI chat functionality
│   │   │   ├── astrology/       # Astrology calculations
│   │   │   ├── birthprofile/   # Birth profile management
│   │   │   ├── config/         # Application configuration
│   │   │   ├── security/       # JWT authentication
│   │   │   └── user/           # User and OAuth management
│   │   │
│   │   └── resources/
│   │       ├── db/migration/   # Flyway migrations
│   │       └── application.properties
│   │
│   └── test/                   # Backend tests
│
├── lib/                        # Swiss Ephemeris dependency
├── pom.xml
├── mvnw
└── .env.example
```

## ⚙️ Getting Started

### Prerequisites

Make sure you have installed:

- Java 24 JDK
- Node.js and npm
- PostgreSQL
- Git

You will also need:
- Google OAuth credentials
- Google Gemini API key

### 1. Clone the Repository

```bash
git clone https://github.com/starheep/astroguide.git
cd astroguide
```

### 2. Configure PostgreSQL

Create a PostgreSQL database for AstroGuide.

Default local configuration:

| Setting | Value |
|---|---|
| Database | astroguide |
| Username | astroguide |
| Password | Your database password |
| Host | localhost |
| Port | 5432 |

### 3. Configure Environment Variables

The backend uses environment variables for sensitive configuration.

| Variable | Description |
|---|---|
| `PORT` | Backend server port |
| `DB_URL` | PostgreSQL JDBC connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `GOOGLE_CLIENT_ID` | Google OAuth client ID |
| `GOOGLE_CLIENT_SECRET` | Google OAuth client secret |
| `ASTROGUIDE_JWT_SECRET` | JWT signing secret |
| `APP_FRONTEND_URL` | Frontend application URL |
| `GEMINI_API_KEY` | Google Gemini API key |

Example local configuration:

```properties
DB_URL=jdbc:postgresql://localhost:5432/astroguide?options=-c%20TimeZone%3DUTC
DB_USERNAME=astroguide
DB_PASSWORD=your_database_password
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
ASTROGUIDE_JWT_SECRET=your_long_random_secret
APP_FRONTEND_URL=http://localhost:5173
GEMINI_API_KEY=your_gemini_api_key
```

**Important:** Never commit real credentials, API keys, or populated `.env` files to GitHub.

### 4. Run the Backend

From the project root:

**Windows PowerShell**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS**

```bash
./mvnw spring-boot:run
```

Backend runs at:

```text
http://localhost:8080
```

Flyway automatically applies database migrations during application startup.

### 5. Run the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at:

```text
http://localhost:5173
```

Configure the frontend API URL using the environment variable expected by the Vite application.

## 🧪 Build and Test

### Backend

```bash
# Windows
.\mvnw.cmd clean package

# Linux / macOS
./mvnw clean package
```

Run backend tests:

```bash
# Windows
.\mvnw.cmd test

# Linux / macOS
./mvnw test
```

### Frontend

```bash
cd frontend
npm install
npm run build
```

Production frontend files are generated inside:

```text
frontend/dist
```

## ☁️ Deployment

live application URL https://astroguide-frontend.onrender.com/


The planned hosting architecture is:

| Component | Platform |
|---|---|
| Frontend | Render Static Site |
| Backend | Render Web Service |
| Database | Neon PostgreSQL |
| Source Code | GitHub |

Cloud deployment and production configuration are in progress.

## 🔐 Security

- Google OAuth 2.0 authentication.
- JWT-based protected API access.
- User-specific birth profile ownership.
- Secure environment-based credential configuration.
- PostgreSQL persistence.
- CORS and CSRF security configuration.

## 🎯 Future Improvements

- Additional astrological analysis.
- Enhanced AI astrologer capabilities.
- Improved dashboard visualizations.
- More personalized interpretations.
- Further performance and deployment improvements.

## ⚠️ Disclaimer

AstroGuide is an astrology and informational application. Its interpretations and predictions are intended for informational and entertainment purposes only. They should not be considered scientifically validated predictions or substitutes for professional medical, financial, legal, or other important advice.

## 👨‍💻 Developer

**Akshat Garg**

B.Tech Computer Science | Java & Full-Stack Development

GitHub: [@starheep](https://github.com/starheep)

---

⭐ If you find this project interesting, consider giving the repository a star!
