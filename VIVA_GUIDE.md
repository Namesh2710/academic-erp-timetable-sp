# Viva guide - where to change what

## Request flow (one example: student opens the timetable)

Browser `student.html` -> `public/js/student-page.js` -> `GET /api/students/me/timetable`
-> `src/routes/apiRoutes.js` (requireLogin, requireRole STUDENT)
-> `controllers/studentController.js` (validates query)
-> `services/timetableService.js` (builds the response, calls `conflictDetector.js`)
-> `repositories/courseRepository.js` and `studentRepository.js` (SQL)
-> PostgreSQL. The JSON comes back and `public/js/timetableView.js` draws it.

Rule of thumb: route = URL and who may call, controller = read and check input, service = logic,
repository = SQL only, entity data = tables in `db/`.

## Login and roles

1. `/auth/google` sends the browser to Google (`authController.startGoogle`).
2. Google returns to `/auth/google/callback`. `config/passport.js` receives the e-mail and calls
   `authService.resolveByEmail`.
3. `authService` decides: employee in the Admin department = ADMIN; student = STUDENT; other employee or unknown = refused.
4. Passport stores only the e-mail in the session. On every request `deserializeUser` looks the person up again,
   so removing a student or employee takes effect at once.
5. API protection: `middleware/auth.js` (`requireLogin`, `requireRole`). Page protection: `pageGuard` in the same file.
6. A student asking for another student's id is stopped in `studentController.studentTimetable` (403).

## "If we want to ..." table

| Change | Places to change |
|---|---|
| Add a column to the timetable (e.g. lecture type) | `db/create_` (and `alter_` if constrained, `insert_` data), `courseRepository.findSessions`, `timetableService` (session mapping), `timetableView.js` (grid block / list / dialog) |
| New role (e.g. Faculty) | `authService.resolveByEmail` and `ROLES`, `middleware/auth.js` (`homeFor`, `pageGuard`), `routes/pageRoutes.js`, new view + page script, `apiRoutes.js` |
| Change which department is Admin | `ADMIN_DEPARTMENT` in `services/authService.js` |
| New API endpoint | route in `apiRoutes.js`, controller function, service function, repository query, test in `tests/api.test.js` |
| New validation rule | `utils/validators.js`, called from the controller; error text comes from `errors/AppError.js` |
| Different error message or status | `middleware/errorHandler.js` (`describe`) |
| Change what counts as a clash | `services/conflictDetector.js` (+ `tests/conflictDetector.test.js`) |
| Show Sunday / change grid hours | `ALL_DAYS`, `PX_PER_MINUTE`, hour range in `timetableView.js` (`buildGrid`) |
| Change colours / look | `public/css/style.css` (`:root` variables, `.c0`-`.c7` course colours) |
| Change session length or cookie rules | `app.js` (`cookie`), `SESSION_HOURS` in `.env` |
| Change database rules | `db/alter_academic_erp.sql` (constraints, indexes) |
| Another login provider | `config/passport.js` and `authController.js` |
| Upload photographs | files go to `uploads/`, path stored in `photograph_path`, served at `/media/...` (`app.js`) |

## Likely questions

- *Why is the role not a column?* It follows from data that already exists, so it cannot get out of step.
- *Why are the constraints in alter_?* Named constraints, easy to change one by one, scripts match the course guidelines.
- *How do you avoid SQL injection?* All queries use parameters ($1, $2); the search text also escapes `%` and `_`.
- *How do you avoid 500 errors?* Input is validated in the controller (400), missing data gives 404 (`NotFoundError`), roles give 401/403,
  database down gives 503. Only real bugs reach 500, and those show a generic message.
- *Why many-to-many join tables?* A student has many courses and a course many students, same for faculty and specialisation.
- *Photograph as blob?* No, only a path (`photograph_path`).
