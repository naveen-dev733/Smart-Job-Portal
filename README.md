# Smart Job Portal 🚀

A full-stack Smart Job Portal web application developed using **Java Spring Boot**, **MySQL**, and **Bootstrap 5**.  
The platform connects job seekers and recruiters with features like job posting, applications, profile management, authentication, and AI-based job assistance.

---

## 📌 Project Overview

Smart Job Portal is a web-based application that helps:

- 👨‍💻 Job Seekers search and apply for jobs
- 🏢 Recruiters post and manage job openings
- 🔐 Secure authentication using JWT
- 📄 Manage resumes and user profiles
- 🤖 AI-powered job matching and skill analysis

The application follows a layered architecture using Spring Boot MVC principles.

---

## ✨ Features

### 👤 User Features

- User registration and login
- JWT-based authentication
- Role-based access control
- Job seeker profile management
- Resume upload
- Search available jobs
- Apply for jobs
- View application status


### 🏢 Recruiter Features

- Recruiter registration/login
- Create job postings
- Manage posted jobs
- View applicants
- Track applications


### 👨‍💼 Admin Features

- Admin dashboard
- Manage users
- Manage job postings
- Monitor platform activities


### 🤖 AI Features

- Smart job matching
- Skill extraction
- Candidate-job compatibility analysis
- AI-based recommendations


---

## 🛠️ Technologies Used

### Backend

- Java 17
- Spring Boot 3.1.5
- Spring MVC
- Spring Data JPA
- Spring Security
- JWT Authentication
- Hibernate ORM
- Maven


### Database

- MySQL 8


### Frontend

- HTML5
- CSS3
- JavaScript
- Bootstrap 5


### Tools

- Eclipse IDE
- MySQL Workbench
- Maven
- Git & GitHub


---

## 🏗️ Project Architecture


Smart Job Portal

├── Controller Layer
│ Handles HTTP requests
│
├── Service Layer
│ Contains business logic
│
├── Repository Layer
│ Database operations using JPA
│
├── Entity Layer
│ Database models
│
├── DTO Layer
│ Data transfer objects
│
└── Security Layer
JWT Authentication & Authorization


---

## 📂 Project Structure


src/main/java/com/jobportal

├── config
│
├── controller
│
├── dto
│
├── model
│
├── repository
│
├── service
│
└── SmartJobPortalApplication.java


---

## ⚙️ Installation & Setup

### 1. Clone Repository

```bash
git clone https://github.com/your-username/smart-job-portal.git
2. Configure Database

Create MySQL database:

CREATE DATABASE smart_job_portal_db;

Update database details in:

src/main/resources/application.properties

Example:

spring.datasource.url=jdbc:mysql://localhost:3306/smart_job_portal_db
spring.datasource.username=your_username
spring.datasource.password=your_password
3. Run Application

Using Maven:

mvn spring-boot:run

or run:

SmartJobPortalApplication.java
🌐 Application URL
http://localhost:8080
🔐 Security

The application uses:

JWT Token Authentication
Password encryption
Role-based authorization

Roles:

USER
RECRUITER
ADMIN

Example:

Login Page
Dashboard
Job Search Page
Admin Panel
🚀 Future Enhancements
Email notifications
Online interview scheduling
Advanced AI resume analysis
Real-time chat between recruiter and candidate
Cloud deployment
