# Match-Me 💘

Match-Me is a full-stack, real-time recommendation platform to connect users based on shared interests, characteristics, and preferences. It’s designed to help people find meaningful friendships connections.

## 🚀 Features

### ✅ Core Functionalities

- **User Registration & Authentication**

  - Unique email and password
  - Passwords hashed with BCrypt
  - JWT-based secure authentication

- **User Profiles**

  - Customizable bio and preferences
  - Upload/change/remove profile pictures
  - Default profile picture fallback
  - Editable profile and biographical info at any time

- **Recommendations Engine**

  - Matches based on 5+ biographical points
  - Proximity-based filtering using GPS coordinates and user radius
  - Scored and ranked recommendations
  - Maximum of 5 strong matches at a time
  - Skipped users are not shown again

- **Connections System**

  - Connect, ignore, or disconnect from users
  - View and manage pending/active connections

- **Real-Time Chat**

  - Chat with matched users only
  - Real-time communication (WebSocket)
  - Unread message indicators
  - Typing status shown live
  - Paginated chat history

- **Online Status**
  - Online/offline indicators for connected users

### 🔒 Privacy & Security

- No exposed user emails
- Profiles visible only to:
  - Recommended users
  - Pending/connected users
- All endpoints secured

---

## 🧩 Technology Stack

| Layer          | Tech Used                           |
| -------------- | ----------------------------------- |
| Frontend       | React, WebSocket                    |
| Backend        | Java, Spring Boot, Spring Security  |
| Database       | PostgreSQL                          |
| Authentication | JWT, BCrypt                         |
| Real-Time      | Spring WebSocket (STOMP)            |
| Geolocation    | Browser Geolocation API + Haversine |

---

## 🛠️ Setup Instructions

### Prerequisites

- Java 17+
- Node.js 18+
- PostgreSQL
- Maven

### Backend (Spring Boot)

```bash
cd match-me
cp .env.example .env  # Add your DB credentials
mvn clean install
mvn spring-boot:run
```

### Frontend (React)

```bash
cd match-me/react
npm install
npm start
```

### Load Fake Users

at application.properties set

```bash
usergenerator.enabled=true # Generate 100 users
```

### API Endpoints

| Endpoint            | Description                    |
| ------------------- | ------------------------------ |
| /me                 | Info about the logged-in user  |
| /me/profile         | User profile (bio, about me)   |
| /me/bio             | Biographical data              |
| /users/{id}         | Name and profile picture       |
| /users/{id}/profile | Profile info (about me, etc.)  |
| /users/{id}/bio     | Bio data for matching          |
| /recommendations    | Up to 5 strong matches         |
| /outstandings       | Outstanding connection request |
| /connections        | Active and pending connections |
