# Academic ERP - Student TimeTable (Spring Boot edition)

This is the Spring Boot migration of the existing Academic ERP Student TimeTable project. The original HTML, CSS and vanilla JavaScript frontend is retained without redesign. PostgreSQL and the original schema/sample-data scripts are retained. The Node.js/Express backend has been replaced with Java 21 + Spring Boot 3.5.6.

## Features preserved
- Google OAuth 2.0 login for Student and Admin accounts; role is resolved from the verified Google email against the PostgreSQL `students` and `employees` tables.
- Student sees only their own timetable; Admin department employees can search students and view their timetables.
- Weekly timetable, course/faculty/specialisation/room/building information, term selection, summary cards, clash detection, empty and unscheduled states, Saturday sessions and print view.
- Search by name/roll number/email, domain filter and pagination.
- JSON REST API, server-side sessions, PostgreSQL-backed Spring Session, input validation and structured errors.

## Stack
- Java 21, Spring Boot 3.5.6
- Spring Web, Spring Security, Spring Security OAuth2 Client
- Spring JDBC (`JdbcTemplate`) and PostgreSQL
- Spring Session JDBC
- Existing HTML/CSS/vanilla JavaScript frontend

## Run locally

1. Install and start PostgreSQL locally (Docker is NOT required). On macOS with Homebrew:
   ```bash
   brew install postgresql@16
   brew services start postgresql@16
   ```
   If PostgreSQL is already installed, just start its service. You can also use Postgres.app instead of Homebrew.
2. Create the application database user and database. Connect to your local PostgreSQL server as its administrator (commonly `postgres` or your macOS database superuser), then run:
   ```sql
   CREATE USER erp WITH PASSWORD 'erp';
   CREATE DATABASE academic_erp OWNER erp;
   ```
   If the `erp` role or `academic_erp` database already exists, do not create it again.
3. From this project directory, create the schema and load sample data:
   ```bash
   psql -h localhost -U erp -d academic_erp -f create_academic_erp.sql
   psql -h localhost -U erp -d academic_erp -f alter_academic_erp.sql
   psql -h localhost -U erp -d academic_erp -f insert_academic_erp.sql
   ```
   Enter the password `erp` when prompted. If your SQL scripts are already applied, do not run the `DROP TABLE` schema script again.
4. Set environment variables (or configure them in your IDE):
   ```bash
   export DATABASE_URL=jdbc:postgresql://localhost:5432/academic_erp
   export DB_USERNAME=erp
   export DB_PASSWORD=erp
   export PORT=3000
   export BASE_URL=http://localhost:3000
   export GOOGLE_CLIENT_ID='your-google-oauth-client-id'
   export GOOGLE_CLIENT_SECRET='your-google-oauth-client-secret'
   ```
5. In Google Cloud Console, configure the OAuth client as a Web application and add this exact redirect URI:
   `http://localhost:3000/auth/google/callback`
   Add the Student and Admin Google accounts as test users. The email addresses must match records in `students.email` and `employees.email`.
6. Run:
   ```bash
   mvn spring-boot:run
   ```
7. Open `http://localhost:3000`.

Google OAuth is disabled until both Google credentials are set. The login page still loads and displays the setup message.

## API endpoints
| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/health` | Public |
| GET | `/api/me` | Signed in |
| GET | `/api/students/me/timetable` | Student |
| GET | `/api/students/{studentId}/timetable` | Student (own record) or Admin |
| GET | `/api/students` | Admin |
| GET | `/api/domains` | Admin |
| POST | `/auth/logout` | Signed in session |

## PostgreSQL without Docker
The application connects to PostgreSQL running directly on your computer at `localhost:5432`. Docker is not used or required. You can manage PostgreSQL with Homebrew services or Postgres.app. If your local PostgreSQL username/password differ from `erp`/`erp`, change `DB_USERNAME` and `DB_PASSWORD` in your environment or update `spring.datasource.username` and `spring.datasource.password` in `src/main/resources/application.properties`.

## Notes
- The original frontend files are in `src/main/resources/static`; `/assets/css`, `/assets/js`, and the HTML screens retain their paths.
- `JdbcTemplate` is used rather than changing the SQL schema to JPA entities, preserving the original PostgreSQL design and query behavior.
- Spring Session JDBC creates its own `SPRING_SESSION` tables on startup. It does not use the old Express `app_session` table.
- Set `COOKIE_SECURE=true` behind HTTPS in production.

### Configure the two sample login emails
The sample SQL intentionally uses placeholder addresses. After loading the sample data, update the two rows to the Google accounts you will use:

```sql
UPDATE students SET email = lower('your.student@gmail.com') WHERE roll_number = 'MT2026059';
UPDATE employees SET email = lower('your.admin@gmail.com') WHERE employee_id = 1;
```

Do not use the same email for both accounts. The database decides whether a Google identity is a Student or Admin; the browser cannot choose its own role.
