


# CRITIQ

CRITIQ is a mini social review platform built with **Jakarta EE (JSP/Servlet)**, **Oracle SQL**, and **JDBC**. It allows users to review media, find taste matches, and engage in community discussions.

## 🛠 Tech Stack

- **Java:** 17+ (Compatible with JDK 24)
- **Build Tool:** Maven 3.9+
- **Server:** Jetty 11 / Tomcat 10 (Jakarta EE 10 support)
- **Database:** Oracle SQL
- **Security:** Password hashing via `jBCrypt`

## 📁 Project Structure

- `src/main/java/com/critiq/controller` — Servlets (Request handling)
- `src/main/java/com/critiq/dao` — JDBC Data Access Objects
- `src/main/java/com/critiq/model` — Data Models (POJOs)
- `src/main/java/com/critiq/service` — Business & Matching logic
- `src/main/java/com/critiq/util` — Database connection & Password helpers
- `src/main/webapp/WEB-INF/views` — JSP pages
- `sql/schema.sql` — Oracle Database schema & sample data

## 🚀 Setup & Deployment

### 1. Database Setup
1. Create an Oracle user/schema (e.g., `critiq`).
2. Run the `sql/schema.sql` script in Oracle SQL Developer.
3. Update `src/main/resources/db.properties` with your local Oracle credentials.

### 2. Building the Project
Run the following command from the project root (adjust the path to your `mvn.cmd` if necessary):
```powershell
& "C:\Path\To\Your\maven\bin\mvn.cmd" clean package
```

### 3. Running via Jetty (Recommended for Dev)
To start the application locally without installing a separate server:
```powershell
& "C:\Path\To\Your\maven\bin\mvn.cmd" jetty:run
```
Access the app at: **`http://localhost:8080/critiq`**

## ✨ Features

- **Auth:** Secure Sign-up and Login.
- **Feed:** Global home feed featuring media review cards.
- **Reviews:** Create posts with ratings, genres, and hashtags.
- **Matching:** Profile page displaying "Taste Matches" based on genre/tag overlap.
- **Messaging:** Direct messaging system between users.
- **Communities:** Create or join groups to post niche-specific reviews.

## 📝 Notes
- Ensure your Oracle Listener is running before starting the server.
- This project uses the **Jakarta** namespace; ensure your server choice (Jetty 11+ or Tomcat 10+) supports Jakarta EE.
- Sample users provided in the SQL script use placeholder hashes; it is recommended to create new users via the UI to test login flow.

---

