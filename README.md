# 🏥 Hospital Role-Based Access Control System (RBAC)

**Subject:** Object-Oriented Analysis and Design (OOAD)  
**Technology:** Java 25 · Spring Boot 3.2 · JavaFX 21 · Hibernate JPA · H2 Database

---

## 📋 Project Overview

A secure, role-based hospital management system that enforces strict access control — each user type can only see and perform operations permitted for their role.

---

## 🚀 How to Run

### Prerequisites
- ✅ JDK 21+ (JDK 25 Temurin confirmed working)
- ✅ Internet connection (first run downloads dependencies)
- ✅ Maven Wrapper (`mvnw.cmd`) — **no Maven installation needed!**

### Launch the Application

**Option 1: Double-click `run.cmd`**

**Option 2: Command line**
```cmd
mvnw.cmd javafx:run
```

**Option 3: Direct Maven**
```cmd
mvnw.cmd compile
mvnw.cmd javafx:run
```

---

## 👤 Default Login Accounts

| Username     | Password   | Role    |
|-------------|-----------|---------|
| `admin`     | `admin123` | ADMIN   |
| `dr.smith`  | `password` | DOCTOR  |
| `dr.jones`  | `password` | DOCTOR  |
| `nurse.jane`| `password` | NURSE   |
| `john.doe`  | `password` | PATIENT |
| `mary.jones`| `password` | PATIENT |
| `bob.martin`| `password` | PATIENT |

---

## 🔐 Role Permissions

| Feature                      | Admin | Doctor | Nurse | Patient |
|-----------------------------|:-----:|:------:|:-----:|:-------:|
| Login / Register             |  ✅   |   ✅   |  ✅   |   ✅    |
| View ALL patient records     |       |   ✅   |  ✅   |         |
| View OWN records only        |       |        |       |   ✅    |
| Add medical record           |       |   ✅   |       |         |
| Prescribe medication         |       |   ✅   |       |         |
| Cancel appointment           |       |   ✅   |  ✅   |         |
| Book appointment             |       |        |       |   ✅    |
| Schedule appointment         |       |        |  ✅   |         |
| Confirm appointment          |       |        |  ✅   |         |
| Manage users                 |  ✅   |        |       |         |
| Assign roles                 |  ✅   |        |       |         |
| Monitor activity logs        |  ✅   |        |       |         |

---

## 🏗️ System Architecture (MVC)

```
┌─────────────────────────────────────────────┐
│                 VIEW LAYER                   │
│  (JavaFX FXML — Login, Doctor, Nurse,        │
│   Patient, Admin Dashboards)                 │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│              CONTROLLER LAYER                │
│  (JavaFX Controllers — Spring @Component)   │
│  LoginController, DoctorController,          │
│  NurseController, PatientController,         │
│  AdminController                             │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│               SERVICE LAYER                  │
│  (Business Logic + Role Enforcement)         │
│  AuthService, DoctorService, NurseService,   │
│  PatientService, AdminService,               │
│  ActivityLogService                          │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│             REPOSITORY LAYER                 │
│  (Spring Data JPA — Hibernate ORM)           │
│  UserRepository, PatientRecordRepository,    │
│  AppointmentRepository, PrescriptionRepo,    │
│  ActivityLogRepository                       │
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│              MODEL LAYER                     │
│  (JPA Entities)                              │
│  User, PatientRecord, Appointment,           │
│  Prescription, ActivityLog                   │
└──────────────────┬──────────────────────────┘
                   │
        ┌──────────▼──────────┐
        │   H2 Database File   │
        │  hospital_rbac_db    │
        └─────────────────────┘
```

---

## 📁 Project Structure

```
ooad pr/
├── pom.xml                          # Maven build config
├── run.cmd                          # One-click launcher
├── mvnw.cmd                         # Maven Wrapper
│
├── src/main/java/com/hospital/rbac/
│   ├── Launcher.java                # JVM entry point
│   ├── HospitalRbacApplication.java # JavaFX Application
│   ├── SpringConfig.java            # Spring Boot config
│   ├── DataInitializer.java         # Seed data
│   │
│   ├── model/          → JPA Entities (User, Role, etc.)
│   ├── repository/     → Spring Data JPA Repositories
│   ├── service/        → Business Logic + RBAC enforcement
│   ├── controller/     → JavaFX UI Controllers
│   └── util/           → SessionManager, PasswordUtil, SpringContext
│
├── src/main/resources/
│   ├── application.properties
│   ├── fxml/           → Login.fxml + 4 Dashboard FXMLs
│   └── styles/         → styles.css
│
└── uml/                → PlantUML diagrams (.puml)
    ├── use_case.puml
    ├── class_diagram.puml
    ├── activity_diagram.puml
    └── state_diagram.puml
```

---

## 🔒 Security Implementation

- **Password Hashing:** BCrypt (strength 12) via Spring Security Crypto
- **Role Enforcement:** Each service method calls `assertRole()` — throws `SecurityException` if role doesn't match
- **Session Management:** `SessionManager` bean clears user on logout
- **Data Isolation:** Patients can only retrieve records where `patient_id = currentUser.id`
- **Audit Trail:** Every significant action logged to `activity_logs` table

---

## 🗃️ UML Diagrams

All diagrams are in the `uml/` folder as PlantUML `.puml` files.

| Diagram | File | Description |
|---------|------|-------------|
| Use Case | `use_case.puml` | All actors and use cases |
| Class | `class_diagram.puml` | Full MVC class hierarchy |
| Activity | `activity_diagram.puml` | Login flow + role operations |
| State | `state_diagram.puml` | Session, Appointment, User account states |

**Render diagrams at:** https://www.plantuml.com/plantuml/uml/

---

## 🛠️ Technologies Used

| Technology | Version | Purpose |
|-----------|---------|---------|
| Java (Temurin) | 25.0.2 | Programming language |
| Spring Boot | 3.2.3 | Dependency injection, application framework |
| JavaFX | 21.0.2 | Desktop UI (FXML + CSS) |
| Hibernate JPA | 6.x | ORM / database interaction |
| H2 Database | 2.x | Embedded file-based SQL database |
| Spring Security Crypto | 6.x | BCrypt password hashing |
| Maven | 3.9.12 | Build tool |
