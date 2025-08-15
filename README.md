# Study Material Management System

A **Spring Boot + MySQL** web application for managing study materials.

Teachers can upload lecture notes, assignments, and resources; students can search, view, and download them.  
This repo contains both **backend** and a **minimal HTML/JavaScript frontend** served directly from Spring Boot.

---

## Features
- **Upload Materials** — Teachers can upload files with title, description, and subject.
- **Search & Filter** — Search by keywords or filter by approval status.
- **Download Files** — Students can download uploaded study materials.
- **Approval Flow** — Admin can approve or reject materials (future enhancement).
- **Minimal Frontend** — Static HTML/CSS/JS pages, no extra frontend build step.

---

## 🖼 Screenshots
> *Add images in `/screenshots` folder and update the links below.*

### 1️⃣ Student List Page
![Student List Page](screenshots/student-list.png)

### 2️⃣ Teacher Upload Page
![Teacher Upload Page](screenshots/teacher-upload.png)

---

## 🛠 Tech Stack
- **Java 17**
- **Spring Boot 3.3.x**
- **Spring Data JPA (Hibernate)**
- **MySQL**
- **HTML / CSS / JavaScript**

---

## 📂 Project Structure
```
smms-backend/
├─ src/
│  ├─ main/
│  │  ├─ java/com/smms/smms_backend/material/   # Material entity + repository + controller
│  │  ├─ java/com/smms/smms_backend/storage/    # File storage service
│  │  ├─ resources/application.properties       # DB + app config
│  │  └─ resources/static/                      # HTML/CSS/JS frontend
├─ pom.xml                                       # Maven config
└─ .gitignore
```

---

## ⚙️ Setup & Run

### 1️⃣ Prerequisites
- Java 17 installed (`java -version`)
- Maven installed (`mvn -v`)
- MySQL installed & running

### 2️⃣ Create Database & User
```sql
CREATE DATABASE smms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'smms_user'@'localhost' IDENTIFIED BY 'smms_pass';
GRANT ALL PRIVILEGES ON smms_db.* TO 'smms_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3️⃣ Configure Application
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/smms_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=smms_user
spring.datasource.password=smms_pass
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### 4️⃣ Run the Application
```bash
./mvnw clean spring-boot:run
```
App will be running at:  
➡ [http://localhost:8080](http://localhost:8080)

---

## 🌐 API Endpoints

### **Materials**
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST   | `/api/materials` | Upload material (multipart/form-data) |
| GET    | `/api/materials` | List all materials |
| GET    | `/api/materials?q=keyword` | Search materials |
| PATCH  | `/api/materials/{id}/approve?value=true` | Approve/reject material |
| GET    | `/api/materials/{id}/download` | Download material |

---

## 🖥 Frontend Pages
- `/` — Student list & search page  
- `/teacher.html` — Teacher upload page 

## 📜 License 

---
This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
