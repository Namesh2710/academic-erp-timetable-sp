-- ============================================================================
-- alter_academic_erp.sql
-- Adds unique keys, foreign keys, check constraints and indexes to the tables
-- built by create_academic_erp.sql. Run it right after the create script.
-- ============================================================================


-- ---------------------------------------------------------------------------
-- 1. Unique constraints
-- ---------------------------------------------------------------------------
ALTER TABLE departments
    ADD CONSTRAINT uq_departments_name UNIQUE (name);

ALTER TABLE employees
    ADD CONSTRAINT uq_employees_email UNIQUE (email);

ALTER TABLE domains
    ADD CONSTRAINT uq_domains_program_batch UNIQUE (program, batch);

ALTER TABLE students
    ADD CONSTRAINT uq_students_roll_number UNIQUE (roll_number),
    ADD CONSTRAINT uq_students_email       UNIQUE (email);

ALTER TABLE courses
    ADD CONSTRAINT uq_courses_course_code UNIQUE (course_code);

-- a course cannot have two sessions that start at the same time on a day
ALTER TABLE course_schedule
    ADD CONSTRAINT uq_course_schedule_slot UNIQUE (course_id, day, start_time);

ALTER TABLE specialisation
    ADD CONSTRAINT uq_specialisation_code UNIQUE (code);

ALTER TABLE specialisation_course
    ADD CONSTRAINT uq_specialisation_course UNIQUE (specialisation_id, course_id);

ALTER TABLE faculty_courses
    ADD CONSTRAINT uq_faculty_courses UNIQUE (faculty_id, course_id);

-- a student can select a course only once
ALTER TABLE student_courses
    ADD CONSTRAINT uq_student_courses UNIQUE (student_id, course_id);


-- ---------------------------------------------------------------------------
-- 2. Foreign keys
--    ON DELETE CASCADE  : the child row has no meaning without the parent
--    ON DELETE RESTRICT : the parent must not vanish while children exist
-- ---------------------------------------------------------------------------
ALTER TABLE employees
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department_id) REFERENCES departments (department_id)
        ON DELETE RESTRICT;

ALTER TABLE students
    ADD CONSTRAINT fk_students_domain
        FOREIGN KEY (domain_id) REFERENCES domains (domain_id)
        ON DELETE RESTRICT;

ALTER TABLE course_schedule
    ADD CONSTRAINT fk_course_schedule_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE;

ALTER TABLE specialisation_course
    ADD CONSTRAINT fk_specialisation_course_specialisation
        FOREIGN KEY (specialisation_id) REFERENCES specialisation (specialisation_id)
        ON DELETE CASCADE,
    ADD CONSTRAINT fk_specialisation_course_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE;

ALTER TABLE faculty_courses
    ADD CONSTRAINT fk_faculty_courses_employee
        FOREIGN KEY (faculty_id) REFERENCES employees (employee_id)
        ON DELETE CASCADE,
    ADD CONSTRAINT fk_faculty_courses_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE CASCADE;

ALTER TABLE student_courses
    ADD CONSTRAINT fk_student_courses_student
        FOREIGN KEY (student_id) REFERENCES students (student_id)
        ON DELETE CASCADE,
    ADD CONSTRAINT fk_student_courses_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON DELETE RESTRICT;


-- ---------------------------------------------------------------------------
-- 3. Check constraints
-- ---------------------------------------------------------------------------
ALTER TABLE departments
    ADD CONSTRAINT ck_departments_capacity CHECK (capacity > 0);

-- e-mail is the key we match a Google login against, so keep it normalised
ALTER TABLE employees
    ADD CONSTRAINT ck_employees_email CHECK (email = lower(email) AND position('@' IN email) > 1);

ALTER TABLE domains
    ADD CONSTRAINT ck_domains_capacity CHECK (capacity > 0),
    ADD CONSTRAINT ck_domains_batch    CHECK (batch BETWEEN 2000 AND 2100);

ALTER TABLE students
    ADD CONSTRAINT ck_students_email           CHECK (email = lower(email) AND position('@' IN email) > 1),
    ADD CONSTRAINT ck_students_roll_number     CHECK (roll_number ~ '^[A-Z]{2,5}[0-9]{7}$'),
    ADD CONSTRAINT ck_students_cgpa            CHECK (cgpa IS NULL OR cgpa BETWEEN 0 AND 10),
    ADD CONSTRAINT ck_students_total_credits   CHECK (total_credits >= 0),
    ADD CONSTRAINT ck_students_graduation_year CHECK (graduation_year IS NULL OR graduation_year BETWEEN 2000 AND 2100);

ALTER TABLE courses
    ADD CONSTRAINT ck_courses_credits       CHECK (credits BETWEEN 1 AND 8),
    ADD CONSTRAINT ck_courses_capacity      CHECK (capacity > 0),
    ADD CONSTRAINT ck_courses_academic_year CHECK (academic_year BETWEEN 2000 AND 2100),
    ADD CONSTRAINT ck_courses_term          CHECK (term IN ('Spring', 'Summer', 'Monsoon'));

ALTER TABLE course_schedule
    ADD CONSTRAINT ck_course_schedule_day  CHECK (day IN ('Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday')),
    ADD CONSTRAINT ck_course_schedule_time CHECK (end_time > start_time);

ALTER TABLE specialisation
    ADD CONSTRAINT ck_specialisation_credits CHECK (credits_required > 0);


-- ---------------------------------------------------------------------------
-- 4. Indexes
--    Primary keys and unique constraints already have an index. These extra
--    ones cover the foreign keys that the timetable query joins on.
-- ---------------------------------------------------------------------------
CREATE INDEX idx_employees_department        ON employees (department_id);
CREATE INDEX idx_students_domain             ON students (domain_id);
CREATE INDEX idx_courses_year_term           ON courses (academic_year, term);
CREATE INDEX idx_course_schedule_course      ON course_schedule (course_id);
CREATE INDEX idx_specialisation_course_course ON specialisation_course (course_id);
CREATE INDEX idx_faculty_courses_course      ON faculty_courses (course_id);
CREATE INDEX idx_student_courses_course      ON student_courses (course_id);
-- (student_id, course_id) is already covered by uq_student_courses

-- expiry clean-up of the session store
CREATE INDEX idx_app_session_expire ON app_session (expire);
