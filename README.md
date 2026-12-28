# 🚀 JobTrack – Job & Placement Management System

**JobTrack** is a full-stack job and placement management platform designed to connect students, recruiters, and administrators in a centralized environment. It streamlines the recruitment process by enabling students to explore job opportunities, recruiters to manage job postings, and administrators to oversee placement activities.

The platform aims to simplify campus recruitment and make job application management more organized, efficient, and accessible.

## ✨ Key Features

### 👨‍🎓 Student Module
- User registration and secure login.
- Create and manage student profiles.
- Browse available job and internship opportunities.
- Apply for jobs and track application status.
- Upload and manage resumes.
- View placement and recruitment updates.

### 🏢 Recruiter Module
- Recruiter registration and authentication.
- Create, update, and manage job postings.
- View student applications.
- Access applicant profiles and resumes.
- Manage recruitment and application statuses.

### 🛡️ Admin Module
- Centralized dashboard for platform management.
- Manage student and recruiter accounts.
- Monitor job postings and applications.
- Oversee placement activities.
- Manage platform data and user access.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | Backend framework |
| Spring Security | Authentication and security |
| JWT | Token-based authentication |
| React.js | Frontend development |
| MySQL | Relational database |
| REST APIs | Frontend-backend communication |
| Maven | Dependency management |
| Git & GitHub | Version control |

## 🏗️ Project Architecture

The application follows a client-server architecture.

```text
              JobTrack Platform
                     |
          +----------+----------+
          |                     |
      React.js              Spring Boot
      Frontend                Backend
          |                     |
          |                 REST APIs
          |                     |
          +---------------------+
                                |
                         Spring Security
                                |
                           JWT Auth
                                |
                             MySQL
                            Database
```

## 📂 Project Structure

```text
JobTrack/
│
├── frontend/
│   ├── public/
│   └── src/
│       ├── components/
│       ├── pages/
│       ├── services/
│       ├── assets/
│       └── App.js
│
├── backend/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/jobtrack/
│           │       ├── controller/
│           │       ├── service/
│           │       ├── repository/
│           │       ├── model/
│           │       ├── config/
│           │       └── security/
│           │
│           └── resources/
│               └── application.properties
│
├── README.md
└── .gitignore
```

## ⚙️ Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/JobTrack.git
```

### 2. Navigate to the Project

```bash
cd JobTrack
```

### 3. Backend Setup

Navigate to the backend directory:

```bash
cd backend
```

Configure your MySQL database and update `application.properties` with your database credentials.

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

### 4. Frontend Setup

Open another terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the React development server:

```bash
npm start
```

## 🔐 Security

- Spring Security for application-level security.
- JWT-based authentication.
- Role-based access control for students, recruiters, and administrators.
- Secure REST API endpoints.

## 🎯 Project Objectives

- Simplify the campus placement process.
- Connect students and recruiters through one platform.
- Improve job application tracking and management.
- Provide centralized recruitment administration.
- Build a scalable and user-friendly placement solution.

## 🔮 Future Enhancements

- AI-powered job recommendations.
- Resume analysis and skill matching.
- Automated interview scheduling.
- Email notifications for application updates.
- Analytics dashboard for placement statistics.

## 👨‍💻 Developer

**Vishwas**  
B.Tech – Computer Science & Engineering (AI & ML)  
ABES Engineering College | 2027

- GitHub: https://github.com/vishwas8671

---

⭐ If you find this project interesting, consider giving it a star!
