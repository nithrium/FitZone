# FITZONE – Gym Management System

A full-stack Gym Management Web Application built with **Java 17**, **Spring Boot 3**, **Spring Security**, **Spring Data JPA**, **Thymeleaf**, **Bootstrap 5**, and **Supabase PostgreSQL**.

Designed to demonstrate the four pillars of Java Object-Oriented Programming (**Encapsulation**, **Inheritance**, **Polymorphism**, and **Abstraction**) alongside a modern dark-charcoal & neon-lime fitness club interface.

---

## 1. Required Software

- **Java Development Kit (JDK) 17** or higher (Eclipse Temurin / Adoptium recommended)
- **Apache Maven 3.9+**
- **Supabase Account** (Free tier PostgreSQL database)
- **Web Browser** (Chrome, Edge, Firefox)

---

## 2. Java & Maven Setup

1. **Install Java 17**:
   - Download from [Adoptium](https://adoptium.net/) and install.
   - Verify installation:
     ```bash
     java -version
     ```
2. **Install Maven**:
   - Download Apache Maven from [maven.apache.org](https://maven.apache.org/download.cgi) and add its `bin` folder to your system `PATH`.
   - Verify installation:
     ```bash
     mvn -version
     ```

---

## 3. Supabase Account & Database Setup

1. Go to [supabase.com](https://supabase.com/) and sign in or create a free account.
2. Click **New Project**, choose an organization, enter a project name (e.g., `fitzone-gym`), set a strong **Database Password** (save this securely), and select a region close to you.
3. Wait 1–2 minutes for Supabase to provision your PostgreSQL database.

### Getting Database Connection Details

1. In your Supabase project dashboard, click **Connect** (top bar) or go to **Project Settings → Database**.
2. Copy the **JDBC** connection string (Direct connection or Session Pooler):
   ```text
   jdbc:postgresql://db.<YOUR_PROJECT_REF>.supabase.co:5432/postgres?sslmode=require
   ```
3. Note your username (`postgres` for direct connection, or `postgres.<YOUR_PROJECT_REF>` for pooler) and the database password you created.

### Executing the SQL Setup File

1. In the Supabase dashboard, open **SQL Editor** from the left sidebar.
2. Click **New Query**.
3. Open `gym_management_supabase.sql` from this project, copy its entire contents, and paste it into the SQL Editor.
4. Click **Run** to create all 8 tables (`users`, `trainers`, `membership_plans`, `memberships`, `exercises`, `workouts`, `trainer_assignments`, `workout_plans`), constraints, indexes, `updated_at` triggers, and sample plans/exercises.

---

## 4. Configuring Environment Variables

Never hardcode real database passwords or secrets in `application.properties` or frontend JavaScript.

Copy `.env.example` to `.env` (optional reference) and set these environment variables in your terminal before running the application:

### Windows PowerShell
```powershell
$env:SUPABASE_DB_URL="jdbc:postgresql://db.YOUR_PROJECT_REF.supabase.co:5432/postgres?sslmode=require"
$env:SUPABASE_DB_USERNAME="postgres"
$env:SUPABASE_DB_PASSWORD="YOUR_SUPABASE_DB_PASSWORD"
$env:FITZONE_SEED_DEMO_DATA="true"
```

### macOS / Linux
```bash
export SUPABASE_DB_URL="jdbc:postgresql://db.YOUR_PROJECT_REF.supabase.co:5432/postgres?sslmode=require"
export SUPABASE_DB_USERNAME="postgres"
export SUPABASE_DB_PASSWORD="YOUR_SUPABASE_DB_PASSWORD"
export FITZONE_SEED_DEMO_DATA="true"
```

> **Note:** Setting `FITZONE_SEED_DEMO_DATA=true` seeds optional local evaluation accounts (`admin@fitzone.local`, `trainer@fitzone.local`, `member@fitzone.local`). Set it to `false` in production.

---

## 5. Running the Spring Boot Application

From inside the `gym-management-system` directory:

```bash
mvn spring-boot:run
```

To run the automated test suite (uses an isolated in-memory PostgreSQL-mode H2 database):

```bash
mvn test
```

---

## 6. Opening the Website

Once Spring Boot starts (`Started GymApplication`), open your browser and visit:

- **Homepage:** `http://localhost:8080/`
- **Login Page:** `http://localhost:8080/login`
- **Member Registration:** `http://localhost:8080/register`

### Role Portals
- **Member:** `/member/dashboard`
- **Trainer:** `/trainer/dashboard`
- **Admin:** `/admin/dashboard`
