# PROJECT REPORT: FITZONE – Gym Management System

## 1. Abstract
FITZONE is a full-stack web application developed using Java 17, Spring Boot, Spring Security, Spring Data JPA, Thymeleaf, and Supabase PostgreSQL. It digitizes and automates core fitness club operations including member registration, membership plan management with automatic expiry calculation, trainer assignments, workout logging with volume analytics, and role-based dashboards for Administrators, Trainers, and Members. The backend architecture is explicitly structured to showcase the four foundational pillars of Java Object-Oriented Programming: Encapsulation, Inheritance, Polymorphism, and Abstraction.

---

## 2. Problem Statement
Traditional gyms frequently rely on manual registers or disconnected spreadsheets to track member profiles, membership renewals, trainer-member pairings, and workout progress. This leads to:
- Inaccurate or lost member and workout records.
- Missed membership expiry dates and manual renewal tracking.
- Lack of structured communication between trainers and assigned members.
- No centralized analytics for gym administrators.

---

## 3. Proposed Solution
FITZONE provides a centralized, role-secured web platform backed by a relational PostgreSQL database hosted on Supabase. Members register online, select membership tiers with automatic expiry computation, log daily exercises, and monitor training volume charts. Trainers view assigned members' workout histories and publish structured workout plans. Administrators manage members, trainers, plans, assignments, and monitor live gym statistics.

---

## 4. Objectives
1. Automate member registration, authentication, and role-based authorization.
2. Implement membership plan selection (`BASIC`, `STANDARD`, `PREMIUM`) with automated start/expiry date calculation and status tracking.
3. Provide a personal Workout Tracker with CRUD operations, ownership enforcement, and progress visualization.
4. Enable Trainer-Member assignment and custom workout plan creation.
5. Demonstrate clean Java OOPS design suitable for academic evaluation.

---

## 5. Existing System vs. Proposed System

| Aspect | Existing Manual System | Proposed FITZONE System |
| :--- | :--- | :--- |
| **Record Keeping** | Paper registers / spreadsheets | Centralized Supabase PostgreSQL database |
| **Membership Expiry** | Manual date checking | Automated `end_date` calculation & status refresh |
| **Workout Tracking** | Physical notebooks | Digital tracker with sets, reps, weight & volume charts |
| **Access Control** | None | BCrypt hashing + Spring Security RBAC (`ADMIN`, `TRAINER`, `MEMBER`) |
| **Trainer Coaching** | Verbal instructions | Digital trainer assignments & persisted workout plans |

---

## 6. Hardware and Software Requirements

### Hardware Requirements
- **Processor:** Dual-core 2.0 GHz or higher
- **RAM:** 4 GB minimum (8 GB recommended)
- **Storage:** 500 MB free disk space
- **Network:** Active internet connection for Supabase PostgreSQL

### Software Requirements
- **Language:** Java 17 (JDK 17)
- **Framework:** Spring Boot 3.3.5 (Spring Web, Spring MVC, Spring Security, Spring Data JPA)
- **Build Tool:** Apache Maven 3.9+
- **Template Engine:** Thymeleaf + Spring Security Extras
- **Frontend:** HTML5, CSS3, Bootstrap 5, JavaScript, Chart.js, Lucide Icons
- **Database:** Supabase PostgreSQL (PostgreSQL JDBC Driver)

---

## 7. System Architecture
FITZONE follows a layered **Model–View–Controller (MVC) + Service + Repository** architecture:
1. **Presentation Layer (Thymeleaf + Bootstrap 5):** Responsive dark-theme UI rendered server-side with CSRF tokens.
2. **Security Layer (Spring Security):** Form-based session authentication, BCrypt password hashing, and URL/method-level role guards.
3. **Controller Layer (`com.fitzone.controller`):** Handles HTTP routing, request binding, validation errors, and view selection.
4. **Service Layer (`com.fitzone.service`):** Business logic interfaces and implementations (membership expiry calculation, ownership verification, dashboard aggregation).
5. **Repository Layer (`com.fitzone.repository`):** Spring Data JPA interfaces executing parameterized queries against PostgreSQL.
6. **Database Layer (Supabase PostgreSQL):** 8 normalized tables with foreign keys, check constraints, indexes, and triggers.

---

## 8. Functional Modules
1. **Public Homepage:** Brand showcase, live membership plans, trainer profiles, facilities, testimonials, and contact details.
2. **Registration & Login:** Validated member registration, duplicate email prevention, BCrypt password hashing, and polymorphic role-based login redirection.
3. **Membership Management:** Plan selection (`BASIC` 1 mo ₹999, `STANDARD` 3 mo ₹2,499, `PREMIUM` 12 mo ₹7,999), automatic expiry calculation, simulated payment confirmation, and history.
4. **Workout Tracker:** Exercise catalog quick-select, weight/sets/reps logging, total volume calculation, Chart.js progress visualization, and edit/delete with ownership checks.
5. **Trainer Management:** Admin trainer CRUD, member-to-trainer assignment, authorized member workout viewing, and workout plan management.
6. **Role Dashboards:** Live database-driven KPIs and charts for Admin, Member, and Trainer.

---

## 9. Database Design
The Supabase PostgreSQL schema (`gym_management_supabase.sql`) defines 8 relational tables:
1. `users` – Base user accounts (`ADMIN`, `TRAINER`, `MEMBER`)
2. `trainers` – Trainer-specific profile attributes (1:1 FK to `users`)
3. `membership_plans` – Available subscription tiers
4. `memberships` – Member subscriptions, dates, status, and simulated payment reference
5. `exercises` – Master exercise catalog
6. `workouts` – Member workout logs
7. `trainer_assignments` – Active/historical trainer-to-member mappings
8. `workout_plans` – Structured training schedules assigned by trainers

---

## 10. OOPS Concepts Used
1. **Abstraction:**
   - `public abstract class User` declares abstract methods `getDashboardType()`, `getDefaultRedirectUrl()`, and `getRoleDisplayName()`.
   - Service interfaces (`UserService`, `MembershipService`, `WorkoutService`, `TrainerService`, `DashboardService`) abstract business contracts from implementations.
2. **Encapsulation:**
   - All domain model fields (`passwordHash`, `email`, `price`, `weightKg`, etc.) are declared `private` and accessed strictly via getters/setters and domain methods.
3. **Inheritance:**
   - `Member extends User`, `Trainer extends User`, and `Admin extends User` reuse common identity, authentication, and timestamp fields from `User`.
4. **Polymorphism:**
   - Each subclass overrides `getDashboardType()`, `getDefaultRedirectUrl()`, `getRoleDisplayName()`, and `getProfileSummary()`.
   - `RoleBasedAuthenticationSuccessHandler` calls `user.getDefaultRedirectUrl()` polymorphically at login without `if/else` role branching.

---

## 11. Testing
Automated integration and unit tests in `FitZoneApplicationTests.java` verify:
- OOPS inheritance and polymorphic method dispatch.
- Member registration, BCrypt password hashing, and duplicate email rejection.
- Membership activation and exact expiry date calculation.
- Workout CRUD operations and strict ownership enforcement.
- Trainer creation, member assignment, and workout plan creation.
- Role-based access control across `/member/**`, `/trainer/**`, and `/admin/**`.

---

## 12. Future Enhancements
- Email/SMS automated reminders prior to membership expiry.
- Integration with a live payment gateway (Razorpay/Stripe) for production billing.
- QR-code gym check-in attendance tracking.
- Nutrition and macro-tracking module.

---

## 13. Conclusion
FITZONE successfully delivers a secure, visually modern, and fully functional Gym Management System powered by Java, Spring Boot, and Supabase PostgreSQL. It solves real-world gym operational challenges while serving as a clean, well-structured demonstration of Java Object-Oriented Programming principles.
