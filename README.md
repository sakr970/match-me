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

Clone repossitory

```bash
git clone https://gitea.kood.tech/oskarkusmin/match-me
```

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

The app can be accessed at <http://localhost:3000/>

### Usage

after running the application you will be guided to welcome page.
![alt text](guide/image.png)

after click on signin, you will have the option to signin or create new account.
![alt text](guide/image-1.png)

For sign up it require only valide email address, username and password.
After succesfully sing up you will be guided to profile page
Navigation buttons will be visiable all the time to siwtch different pages [chat, connection, option, log-out]
![alt text]

Complete profile to get recommendations.
at connections tab, there is 3 sections
-recommendations, for best matches with other users, you can check their profiles, connect/reject recommendations.
-outstanding, for other users who would like to get connected with you, you can check their profiles, connect/reject recommendations.
-connections, for users who are in connection with you, , you can check their profiles, disconnect connection.
**_ once rejected/disconnect you wont see the user again _**
![alt text](image-2.png)

### Load Fake Users

at application.properties set

```bash
usergenerator.enabled=true # Generate 100 users
```

### API Endpoints

| Endpoint             | Description                    |
| -------------------- | ------------------------------ |
| /users/me            | Info about the logged-in user  |
| /users/me/profile    | User profile (bio, about me)   |
| /users/me/bio        | Biographical data              |
| /users/me/location   | Geolocation data               |
| /users/{id}          | Name and profile picture       |
| /users/{id}/profile  | Profile info (about me)        |
| /users/{id}/bio      | Bio data for matching          |
| /users/{id}/location | Geolocation data for matching  |
| /recommendations     | Up to 5 strong matches         |
| /outstanding         | Outstanding connection request |
| /connections         | Active and pending connections |

## Support

For further assistance, contact the Match-me IT team.
