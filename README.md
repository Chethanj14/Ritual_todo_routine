# Ritual Todo – Smart Daily Routine Management System

A full-stack web application built using Spring Boot, MySQL, JWT Authentication, HTML, CSS, and JavaScript to help users manage daily routines through structured ritual-based task planning.

## Features

- User Registration & Login
- JWT Authentication & Authorization
- Daily Ritual Sections
  - Morning
  - Afternoon
  - Evening
  - Night
- Task CRUD Operations
- Default Task Seeding
- Dashboard Analytics
- Guru AI Motivational Feedback
- Dark Mode Support
- Section Countdown Timer
- MySQL Database Integration
- Responsive UI

---

## Tech Stack

### Backend
- Java 21
- Spring Boot 3.x
- Spring Security
- Spring Data JPA
- JWT
- Maven

### Database
- MySQL 8.x

### Frontend
- HTML5
- CSS3
- JavaScript

### Testing
- JUnit 5
- Mockito
- jqwik

---

## Project Architecture

Frontend (HTML/CSS/JS)
↓
Spring Boot REST API
↓
JWT Authentication
↓
Spring Data JPA
↓
MySQL Database

---

## How the Project Was Developed

### Phase 1: Project Setup

- Created Spring Boot Maven Project
- Added dependencies:
  - Spring Web
  - Spring Security
  - Spring Data JPA
  - Validation
  - JWT
  - MySQL Connector

### Phase 2: Database Design

Created:

- users table
- tasks table

Implemented:

- User Entity
- Task Entity
- Category Enum
- Section Enum
- Priority Enum

### Phase 3: Authentication

Implemented:

- Signup API
- Login API
- JWT Token Generation
- JWT Validation
- Security Configuration

### Phase 4: Task Management

Implemented:

- Create Task
- Read Task
- Update Task
- Delete Task

Implemented ownership validation to ensure users can only access their own tasks.

### Phase 5: Dashboard

Implemented:

- Completion Percentage
- Section Statistics
- Daily Progress
- Guru AI Feedback

### Phase 6: Frontend

Developed:

- Login Page
- Signup Page
- Dashboard Page
- Dark Mode
- Task Sections
- Progress Bars

---

## API Endpoints

### Authentication

POST

```http
/api/auth/signup
```

```http
/api/auth/login
```

### Tasks

GET

```http
/api/tasks
```

POST

```http
/api/tasks
```

PUT

```http
/api/tasks/{id}
```

DELETE

```http
/api/tasks/{id}
```

### Dashboard

GET

```http
/api/dashboard
```

---

## Database Setup

### Create Database

```sql
CREATE DATABASE ritualtodo;
```

### Update application.properties

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ritualtodo
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

jwt.secret=YOUR_SECRET_KEY
```

---

## Running the Project

### Clone Repository

```bash
git clone https://github.com/YOUR_USERNAME/ritual-todo.git
```

```bash
cd ritual-todo
```

### Build Project

```bash
mvn clean install
```

### Run Spring Boot Application

```bash
mvn spring-boot:run
```

OR

```bash
java -jar target/ritual-todo-1.0.0.jar
```

---

## Open in Browser

Frontend:

```text
http://localhost:8080
```

Dashboard:

```text
http://localhost:8080/dashboard.html
```

Signup:

```text
http://localhost:8080/signup.html
```

Login:

```text
http://localhost:8080/login.html
```

---

## Screenshots

Add screenshots here after deployment.

---

## Future Improvements

- Email Verification
- Password Reset
- AI-powered Personalized Suggestions
- Mobile App Version
- Cloud Deployment
- Push Notifications

---

## Author

Chethan Poojary

Information Science & Engineering

NMAM Institute of Technology

---

## GitHub Repository

https://github.com/YOUR_USERNAME/ritual-todo

## Live Demo

https://YOUR_RENDER_URL.onrender.com
