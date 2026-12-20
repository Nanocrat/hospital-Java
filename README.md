# 🏥 City Hospital – Hospital Management System (Java)

**Course:** CCS2304-CS244 Advanced Programming Applications
**Built with:** Java 21 · Spring Boot (Web, MVC, Data JPA) · Thymeleaf · MySQL · Bootstrap 5

Patients book appointments online, doctors manage the appointments booked with them, and admins manage the whole hospital.

| Member | Name |
|--------|------|
| Member 1 | Osama |
| Member 2 | Ali |
| Member 3 | Peter |
| Member 4 | Nuri |
| Member 5 | ElTayeb |

## Requirements checklist

| Requirement | Where |
|---|---|
| Spring Web / Spring MVC | `controller/` (controllers), `templates/` (views), `model/` (models) |
| Spring Data JPA | `repository/` interfaces, `@Entity` classes in `model/` |
| Relational database | MySQL, database `hospital_java` (schema in `database/schema.sql`) |
| Thymeleaf | `src/main/resources/templates/` |
| Register / login / logout + session | `AuthController`, `AuthInterceptor` (HttpSession) |
| Input validation on all fields | `dto/` form classes (`@NotBlank`, `@Email`, `@Pattern` …) + `@Valid` |
| Two+ roles with different features, profile and home pages | Admin, Doctor, Patient — `AdminController`, `DoctorController`, `PatientController`, `profile.html` |
| Operations history | `ActivityLog` entity, **History** page (`/history`) |
| **Bonus: cookie handling** | "Remember my email" on the login page (`rememberedEmail` cookie) |

## System design (UML) and database schema

Diagram sources (Mermaid) and PNGs are in [`docs/diagrams/`](docs/diagrams). The SQL schema is in [`database/schema.sql`](database/schema.sql).

**UML class diagram – domain model**

![UML class diagram](docs/diagrams/class-diagram.png)

**UML class diagram – MVC layers**

![MVC layers diagram](docs/diagrams/layers-diagram.png)

**Database schema – ER diagram**

![ER diagram](docs/diagrams/er-diagram.png)

## Demo accounts (password for all: `password`)

| Role | Email |
|---|---|
| Admin | admin@hospital.com |
| Doctor | sara@hospital.com |
| Doctor | omar@hospital.com |
| Patient | patient@hospital.com |

They are created automatically the first time the app starts (`DataSeeder.java`).

## How to run (Eclipse)

1. Start **MySQL** (e.g. XAMPP Control Panel → MySQL → Start). Default user `root` with an empty password is assumed — change `src/main/resources/application.properties` if yours is different.
2. In Eclipse: **File → Import → Maven → Existing Maven Projects**, choose this folder, **Finish**. Wait for the dependencies to download.
3. Open `src/main/java/com/cityhospital/hospital/HospitalApplication.java` → right-click → **Run As → Java Application** (or **Spring Boot App** if Spring Tools is installed).
4. Open <http://localhost:8080>.

The database `hospital_java` and all tables are created automatically.

From a terminal instead: `mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).
