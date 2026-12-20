# Role-Based Access Control (RBAC) System

**Task ID:** JV-SE-002  
**Student Code:** DAS-SE-002  
**Company/platform shown in task:** Data Alcott Systems / freeinternships.in

A beginner-friendly Java Spring Boot web application demonstrating role-based access control, user registration, admin role management, protected pages, and audit logs.

## Features
- Login/logout with Spring Security
- BCrypt password hashing
- Public registration always assigns the `USER` role
- Admin-only user listing, role assignment and account activation/deactivation
- Manager area protected for `ADMIN` and `MANAGER`
- Audit records for registrations and admin changes
- Thymeleaf web pages and responsive CSS
- MySQL configuration for normal use
- H2 demo profile for quick local smoke testing

## Requirements
- Java 17+
- Maven 3.6+ (or use the Maven wrapper if you add one)
- MySQL 8+ for the MySQL profile

## Quick demo (no MySQL required)
From the project root, run:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

Then open `http://localhost:8080`.

Demo administrator:
- Username: `admin`
- Password: `ChangeMe123!`

**Change the demo password before any real deployment.** The demo account is seeded for learning and must not be used in a public production deployment.

Register a new account using the Register link. New public accounts always receive the `USER` role. Sign in as `admin` to visit `/admin/users` and change roles.

## Run with MySQL
1. Start MySQL.
2. Create the database and (optionally) a dedicated database user using the commands in `database.sql`.
3. Configure environment variables; do not commit real passwords:
   - `DB_URL=jdbc:mysql://localhost:3306/rbac_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
   - `DB_USERNAME=rbac_user`
   - `DB_PASSWORD=your_real_local_password`
4. Run:

```bash
mvn spring-boot:run
```

## Access rules
| URL | Allowed roles |
|---|---|
| `/` | Any authenticated user |
| `/manager` | ADMIN, MANAGER |
| `/admin/users` | ADMIN |
| `/audit` | ADMIN |
| `/register` | Public |
| `/login` | Public |

## Database notes
Hibernate creates the `app_users` and `audit_logs` tables from the entity classes. `database.sql` creates the database and documents the optional local DB user commands.

## Important scope note
This is a learning/demo RBAC implementation, not a production-certified security product. Before production use, add CSRF-aware integration tests, stronger admin account provisioning, account recovery, rate limiting/lockout, robust audit coverage, permission-level granularity, secret management, and deployment hardening. The task brief lists additional advanced requirements (permission groups, dynamic permission-based menus, detailed access logs/reports, and live deployment) that are not fully implemented in this starter version.

## Suggested screenshots for submission
Capture at least these pages after running the app:
1. Login
2. Registration
3. Dashboard as USER
4. Dashboard as ADMIN
5. User Management
6. Manager Area
7. Audit Logs

## Task link
Add the internship task/blog link supplied by your platform to your final submission README and YouTube description, as required by the task instructions.
