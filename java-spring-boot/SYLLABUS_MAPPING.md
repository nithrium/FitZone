# BCSOO307 – Object-Oriented Programming with Java: Codebase Mapping

This document maps every concept in the **BCSOO307 (2025–2026)** syllabus to its implementation inside `gym-management-system`.

## Part A: Core Java & Design Patterns

| # | Syllabus Concept | Implementation in FITZONE |
|---|---|---|
| 1 | **Encapsulation & Access Modifiers** | `model/User.java`, `model/Member.java`, `model/Trainer.java`, `model/Workout.java` (`private` fields, `public` getters/setters) |
| 2 | **Looping Construct + Array of Objects** | `oop/GymStoreCatalog.java` (`toArraySnapshot()`), `service/impl/*` |
| 3 | **String Handling, Validation & Operations** | `oop/MemberStringUtils.java` (`substring()`, `toUpperCase()`, `toLowerCase()`, `contains()`, `endsWith()`, `replace()`, `charAt()`) |
| 4 | **File Handling & Exception Handling** | `oop/GymRecordFileService.java` (`BufferedWriter`/`FileWriter`, `BufferedReader`/`FileReader`, `IOException`), `controller/GlobalExceptionHandler.java` |
| 5 | **Collections, Sorting (`Comparator`) & ID Search** | `oop/GymStoreCatalog.java` (`ArrayList`, `HashMap`, `Comparator.comparing`, `removeIf`, `findById`) |
| 6 | **Object Tracking with `static` Members & Limit** | `oop/GymPassTracker.java` (`static` array + `static` counter, max 10 objects, `printCreationOrder()`, `printContentByOrder()`) |
| 7 | **Optimized Inheritance Hierarchies** | `model/User.java` (abstract base) → `Member.java`, `Trainer.java`, `Admin.java` |
| 8 | **Factory Method Design Pattern** | `oop/WorkoutProgramFactory.java` (`WorkoutProgram` interface + `StrengthProgram`, `HypertrophyProgram`, `CardioProgram`) |
| 9 | **Singleton Pattern & Multithreading** | `oop/GymNotificationQueue.java` (Double-checked `Singleton`, `BlockingQueue`, `Sender extends Thread`, `Receiver implements Runnable`) |
| 10 | **Adapter Design Pattern** | `oop/PaymentGatewayAdapter.java` (`PaymentProcessor` interface + `PayPalAdapter`, `StripeAdapter`) |

## Part B: Open-Ended Concepts

- **Polymorphism & Inheritance:** `model/User.java` (`getDashboardType()`) overridden in `Member`, `Trainer`, `Admin`; service interfaces (`UserService`, `MembershipService`, etc.) implemented by `*ServiceImpl`.
- **Exception Handling:** `controller/GlobalExceptionHandler.java` + `try-catch` in `oop/GymRecordFileService.java`.
- **Abstract Classes:** `public abstract class User` in `model/User.java`.
- **Multi-threading:** `oop/GymNotificationQueue.java` (`Thread`, `Runnable`, `BlockingQueue`).
- **String/File Handling:** `oop/MemberStringUtils.java` & `oop/GymRecordFileService.java`.
- **JDBC:** PostgreSQL JDBC driver (`org.postgresql:postgresql` in `pom.xml`, `application.properties`).
- **Hibernate:** Spring Data JPA / Hibernate ORM (`@Entity`, `@Table`, `JpaRepository` in `model/*` and `repository/*`).

## Verification Tests
All syllabus concepts are covered in `src/test/java/com/fitzone/SyllabusConceptsTest.java`.
