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
- Node.js 18+ and npm 8+
- PostgreSQL
- Maven

### 🔍 Clone Repository

```bash
git clone https://gitea.kood.tech/mohamedsakr/match-me.git
cd match-me
```

### 📦 Database Setup

1. Install PostgreSQL if you don't have it already

```
https://www.postgresql.org/download/
```

2. Create a PostgreSQL database for the application:

```bash
psql -U postgres
CREATE DATABASE matchme;
CREATE USER matchmeuser WITH ENCRYPTED PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE matchme TO matchmeuser;
\q
```

> **Tip:** You can access the PostgreSQL shell by running `psql` in terminal (Mac/Linux) or using the SQL Shell (psql) app on Windows. If you installed PostgreSQL with pgAdmin, you can create the database and user from there.

3. Configure database connection:

```bash
# Copy the example .env into the resources folder used by the application
# (or create/edit `src/main/resources/.env` directly)
cp src/main/resources/.env.example src/main/resources/.env
```

4. Edit the `.env` file with your database credentials:

```
POSTGRE_USER=matchmeuser
POSTGRE_PASSWORD=your_password
SECRET=your_secure_random_string
POSTGREDB=matchme
```

### 🖥️ Backend Setup (Spring Boot)

1. Build the application

```bash
mvn clean install
```

2. To populate the database with sample data (optional)

```bash
# Edit src/main/resources/application.properties
# Find and set: usergenerator.enabled=true
```

3. Run the backend server

```bash
mvn spring-boot:run
```

The backend will be available at: http://localhost:8080/

### 🌐 Frontend Setup (React)

```bash
cd react
npm install
npm start
```

App will be available at: <http://localhost:3000/>

### 🔍 Verifying Setup

1. After starting both backend and frontend, navigate to http://localhost:3000/
2. You should see the landing page shown in the Usage Overview section
3. If using sample data, you can log in with:
   - Email: user1@example.com
   - Password: password1

### 🛠️ Troubleshooting

- **Database Connection Issues**: Verify PostgreSQL is running and credentials in `.env` are correct
- **Port Conflicts**: Ensure ports 8080 (backend) and 3000 (frontend) are available
- **Java/Maven Errors**: Check Java version with `java -version` and Maven with `mvn -v`
- **Frontend Build Errors**: Make sure Node.js version is compatible (v18+)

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

- Customize your bio, interests, profile picture, and location and radius preferences (Defining your interests is required to access recommendations).
- Current location is fetched through browser IP. you have option to change other city.
  ![Profile tab](guide/image-4.png)

---

### 💬 Chat

- Communicate in real-time with users you are matched with
- Inbox is ordered by latest active conversation and updates in real time
- Unread message badge included on the chat navigation button showing total count of received unread messages and individual badges with separate counts for each conversation.
- Features an online status indicator, typing indicator and message timestamps (can be revealed by clicking on a message or mouse hovering over it for a moment)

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

## Additional notes

### ⚠️ Advice for testing

When testing the parts of the application which requires interaction between different users, we advise to do so in incognito/private browsing mode if it is done on the same device with the same browser. The reason being that a locally stored token is being used and regularly updated which can cause conflicts such as issues with one of the users getting logged out or conflicts with WebSocket connections.  
Separate incognito windows will therefore each have their own separately stored tokens for their session.

### Explanation of matching logic

- **Shared interests:** Users are matches based on their shared interests. The more interests they have in common, the higher the matching score. Recommendations are provided to the user in order of highest matching score first.
- **Proximity:** The application calculates the distance between users based on their latitude and longitude coordinates. Users can also set a radius preference limit the maximum distance for possible connections.
- **Preference matches:** Users can specify an interest (targetLike) that they prefer their recommended connections to have. If a user sets a preferred interest in their profile, their recommendations will prioritize those that have liked that interest (sorted by matching score internally)
- **Filtering unreasonable matches:** If two users do not share a single common interest, they will not appear in each others recommendations (matching score of 0).

### UserGenerator explanation

If there is an empty database, upon the application being started for the first time a set of 100 sample users will be populated into the database for testing purposes. They will be randomly assigned likes and either Tallinn or Tartu as their city. Half of them will randomly have a target like set as well.
Each user will have a sequential username, email and password generated for them.
For example, the first users login will be:

- Email: user1@example.com
- Password: password1
  The UserGenerator will only populate a database that doesn't have users. If you wish to start fresh, the database will have to be cleared.

### Explanation of chat messaging pagination

Chat message history in each conversation is by default paginated to show 30 messages per page. In a long chat conversation, the user can scroll to the top (earliest) message and click a button to load another 30 older messages.
For easier testing, the page size can be adjusted by changing the useState default value in `Chat.js` on line 12.  
(`/match-me/react/src/views/selections/messaging/Chat.js`)

```javascript
const [pageSize] = useState(30); //Adjust this use state for the message history pagination size
```

### Users endpoints

The endpoint `/users/{id}` provides some information about a user either has a connection or is able to connect. However, if a user rejects a connection or later disconnects from a user, for them the users endpoint will return a 404 Not Found. This can be tested in postman (it is required to add a token in the header for this to work).

---

## 📚 GraphQL API Documentation

### Overview

The Match-Me server exposes a full-featured GraphQL API for efficient, mobile-friendly data access. All REST functionality is available via GraphQL, and you can fetch deeply nested data in a single request.

### Playground

- The GraphQL Playground (GraphiQL) is available at `/graphiql` **only in developer mode**.

- To enable the playground set `app.developer-mode=true` in `src/main/resources/.env` (or export
  the environment variable `APP_DEVELOPER_MODE=true` before starting the app). The application
  reads the property `app.developer-mode` and the playground will be exposed at `/graphiql` when
  enabled.

### Endpoint

- **GraphQL Endpoint:** `POST http://localhost:8080/graphql`

### Authentication

- Some queries require a Bearer token in the `Authorization` header.
- Obtain a token via the REST `POST http://localhost:8080/users/signin` endpoint.
- Set the email and password at body to get the Bearer and use it with graphql

```JSON
{
  "email": "user10@example.com",
  "password": "password10"
}
```

### Example Queries

#### Get Current User

```graphql
query {
  me {
    id
    email
    username
    profilePicture
    about
    city
    longitude
    latitude
    radius
    targetLike
    likes
  }
}
```

#### Get Recommendations with Nested Data

```graphql
query {
  recommendations {
    id
    email
    username
    profilePicture
    about
    city
    longitude
    latitude
    radius
    targetLike
    likes
  }
}
```

#### Get Bio by ID

```graphql
query {
  bio(id: 1) {
    id
    likes
    about
  }
}
```

### Error Handling

- Errors are returned in the standard GraphQL error format.
- Common errors include authentication failures, missing resources, and validation errors.

### Performance

- The API uses DataLoader to batch and cache nested data fetching, preventing N+1 query problems.
- All queries are optimized for mobile data usage.

### Testing

- Use Postman, Altair, or any GraphQL client.
- Always include the `Authorization: Bearer <token>` header for protected queries.

### 🔔 Real-Time Features: GraphQL Subscriptions

The Match-Me API supports real-time updates using GraphQL subscriptions. This allows clients to receive live updates (such as user status changes or connection status) without polling the server.

#### **How to Use Subscriptions**

- **Endpoint:**  
  `ws://localhost:8080/graphql`
- **Protocol:**  
  `graphql-ws` (supported by Altair, Apollo Studio, GraphQL Playground)

#### **Example Subscription Queries**

- **User Online Status**
  ```graphql
  subscription {
    userStatusChanged(userId: 123) {
      userId
      status
    }
  }
  ```
- **Connection Status Updates**
  ```graphql
  subscription {
    connectionStatusChanged(userId: 123) {
      userId
      status
    }
  }
  ```
- **Ping (for testing)**
  ```graphql
  subscription {
    ping
  }
  ```

#### **Testing Subscriptions**

- Use [Altair](https://altair.sirmuel.design/), [Apollo Studio](https://studio.apollographql.com/), or [GraphQL Playground].
- Set the endpoint to `ws://localhost:8080/graphql`.
- Paste your subscription query and click "Start Subscription".
- Trigger an event (e.g., user connects/disconnects, connection status changes) to see real-time updates.

#### **Notes**

- Subscriptions are only available when the backend is running and WebSocket support is enabled.
- If you are behind a proxy or using HTTPS, update the `ws://` URL to `wss://`.
