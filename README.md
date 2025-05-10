# 💘 Match-Me — Intelligent People Matcher

**Match-Me** is a full-stack, real-time recommendation platform designed to connect users based on shared interests, proximity, and personality traits. Whether you're looking for friends, professional contacts, or people to share hobbies with, Match-Me helps create meaningful connections.

---

## 🚀 Features

### 👤 User Registration & Authentication

- Secure sign-up with email and password
- Passwords hashed using **BCrypt**
- JWT-based authentication for secure sessions

### 📝 Profile Management

- Create and edit rich user profiles (bio, interests, preferences)
- Upload, change, or remove profile pictures
- Default placeholder shown if no picture is uploaded
- Profiles editable at any time

### 💡 Smart Recommendation Engine

- Matches based on 5+ biographical attributes
- **Proximity filtering** using browser geolocation and user-defined radius
- Dynamic match scoring and ranking
- Up to **5 strong recommendations** shown at a time
- Skipped or disconnected users will not reappear

### 🤝 Connections

- Connect or dismiss recommendations
- View incoming connection requests
- Manage active connections
- One-click disconnect

### 💬 Real-Time Chat

- Start a chat with connected users only
- WebSocket-powered real-time messaging (no polling)
- Paginated chat history
- Typing indicators and unread message badges
- Online/offline status shown live

### 🔐 Privacy & Access Control

- No email exposure — visible only to the owner
- Profiles only accessible by:
  - Matched users
  - Pending/outstanding connection requests
  - Confirmed connections
- All endpoints are secured and authenticated

---

## 🧩 Tech Stack

| Layer          | Technology                          |
| -------------- | ----------------------------------- |
| Frontend       | React, WebSocket                    |
| Backend        | Java, Spring Boot, Spring Security  |
| Database       | PostgreSQL                          |
| Authentication | JWT, BCrypt                         |
| Real-Time      | Spring WebSocket (STOMP)            |
| Geolocation    | Geolocation API + Haversine Formula |

---

## 🛠️ Getting Started

### ✅ Prerequisites

- Java 17+
- Node.js 18+
- PostgreSQL
- Maven

### 🔍 Clone Repository

```bash
git clone https://gitea.kood.tech/oskarkusmin/match-me
```

### 🖥️ Backend Setup (Spring Boot)

```bash
cd match-me
cp .env.example .env  # Add your DB credentials
mvn clean install
mvn spring-boot:run
```

### 🌐 Frontend Setup (React)

```bash
cd match-me/react
npm install
npm start
```

App will be available at: <http://localhost:3000/>

### 🧪 Load Fake Users

To preload the database with sample data (100 users):

```properties
# In application.properties
usergenerator.enabled=true
```

Restart the backend to trigger user generation.

### 📱 Usage Overview

After launching the app:

1. You're welcomed with a landing page.  
   ![Welcome Page](guide/image.png)

2. From there, you can sign in or register a new account.  
   ![Sign In](guide/image-1.png)

3. Registration requires a valid email, username, and password.  
   ![Register](guide/image-3.png)

4. After signing in, you’ll be redirected to your **Profile** page to complete your information.

---

### 🧭 Navigation Tabs

- **Profile** – View and edit your profile details
- **Chat** – Real-time chat with confirmed matches
- **Connections** – Manage matches, requests, and existing connections
- **Options** – Change password or delete your account
- **Logout** – End your current session

---

### 🧾 Profile

- Customize your bio, interests, profile picture, and location and radius preferences
- Current location is fetched through browser ip. you have option to change other city.
- Required to access recommendations
  ![Profile tab](guide/image-4.png)

---

### 💬 Chat

- Communicate in real-time with users you are matched with
- Inbox is order by latest
- Notification for unread messages

  ![Inbox tab](guide/image-5.png)

- Typing and unread message indicators are visible
- Pagination for 50 messages

  ![Chat view](guide/image-6.png)

---

### 🔗 Connections

- **Recommendations**  
  View your top 5 best matches based on bio and proximity.  
  You can view profiles and choose to **Connect** or **Ignore**.

- **Outstanding**  
  See connection requests from other users.  
  You can **Accept** or **Ignore** these requests.

- **Connections**  
  Your list of confirmed matches.  
  You can view their profiles and choose to **Disconnect**.  
  ![Connections Tab](guide/image-2.png)

> ⚠️ **Note:** You must complete your profile to begin receiving recommendations.  
> ❌ Once a user is **Ignored** or **disconnected**, they will no longer be shown again.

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

## Credit
Project by:
- Mohamed Sakr
- Matthias Piiri
- Oskar Kusmin

## Additional notes
### Explanation of matching logic
- **Shared interests:** Users are matches based on their shared interests. The more interests they have in common, the higher the matching score. Recommendations are provided to the user in order of highest matching score first.
- **Proximity:** The application calculates the distane between users based on their latitude and longitude coordinates. Users can also set a radius preference limit the maximum distance for possible connections.
- **Preference matches:** Users can specifuy an interest (targetLike) that they prefer their recommended connections to have. If a user sets a preferred interest in their profile, their recommendations will prioritise those that have liked that interest (sorted by matching score internally)
- **Filtering unreasonable matches:** If two users do not share a single common interest, they will not appear in each others recommendations (matching score of 0).  
