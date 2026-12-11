-- ============================================================================
-- insert_academic_erp.sql
-- Sample data for the Student TimeTable use case (Monsoon 2026 term).
--
-- All people other than the project owner are made up.
--
-- LOGIN ACCOUNTS
--   Normal user (student) : student.login@example.com  -> Namesh, MT2026059
--   Admin (Admin dept)    : admin.login@example.com    -> Kavita Rao
-- These two addresses are placeholders. Replace them with the two real Google
-- accounts you will sign in with (either edit this file, or put them in .env
-- and run `npm run db:setup`, which swaps them in for you).
-- ============================================================================


-- ---------------------------------------------------------------------------
-- departments
-- ---------------------------------------------------------------------------
INSERT INTO departments (department_id, name, capacity) VALUES
    (1, 'Admin',    10),
    (2, 'Accounts',  8),
    (3, 'Faculty',  60),
    (4, 'Estate',    6),
    (5, 'Outreach',  6);

-- ---------------------------------------------------------------------------
-- employees (ids 1-5 are staff, 6-15 are faculty)
-- ---------------------------------------------------------------------------
INSERT INTO employees (employee_id, first_name, last_name, email, title, department_id) VALUES
    ( 1, 'Kavita',   'Rao',          'admin.login@example.com',        'Academic Administrator', 1),
    ( 2, 'Sandeep',  'Mishra',       'sandeep.mishra@iiitb.example',   'Administrative Assistant', 1),
    ( 3, 'Farida',   'Sheikh',       'farida.sheikh@iiitb.example',    'Accounts Officer', 2),
    ( 4, 'Ramesh',   'Gowda',        'ramesh.gowda@iiitb.example',     'Estate Manager', 4),
    ( 5, 'Pallavi',  'Nambiar',      'pallavi.nambiar@iiitb.example',  'Outreach Coordinator', 5),
    ( 6, 'Sunil',    'Varghese',     'sunil.varghese@iiitb.example',   'Professor', 3),
    ( 7, 'Lakshmi',  'Narayanan',    'lakshmi.narayanan@iiitb.example','Professor', 3),
    ( 8, 'Farhan',   'Qureshi',      'farhan.qureshi@iiitb.example',   'Associate Professor', 3),
    ( 9, 'Isha',     'Bhattacharya', 'isha.bhattacharya@iiitb.example','Assistant Professor', 3),
    (10, 'Mohan',    'Rangarajan',   'mohan.rangarajan@iiitb.example', 'Professor', 3),
    (11, 'Neha',     'Kapoor',       'neha.kapoor@iiitb.example',      'Associate Professor', 3),
    (12, 'Pradeep',  'Hegde',        'pradeep.hegde@iiitb.example',    'Assistant Professor', 3),
    (13, 'Anita',    'Joseph',       'anita.joseph@iiitb.example',     'Professor', 3),
    (14, 'Suresh',   'Babu',         'suresh.babu@iiitb.example',      'Associate Professor', 3),
    (15, 'Ritu',     'Malhotra',     'ritu.malhotra@iiitb.example',    'Assistant Professor', 3);

-- ---------------------------------------------------------------------------
-- domains
-- ---------------------------------------------------------------------------
INSERT INTO domains (domain_id, program, batch, capacity, qualification) VALUES
    (1, 'M.Tech CSE',  2026, 150, 'B.E./B.Tech in CS, IT or a related branch with a valid GATE score'),
    (2, 'M.Tech ECE',  2026,  80, 'B.E./B.Tech in ECE, EE or a related branch with a valid GATE score'),
    (3, 'iM.Tech CSE', 2026, 100, 'Class XII with Physics, Chemistry and Mathematics; JEE Main rank'),
    (4, 'iM.Tech ECE', 2026,  60, 'Class XII with Physics, Chemistry and Mathematics; JEE Main rank');

-- ---------------------------------------------------------------------------
-- students
-- ---------------------------------------------------------------------------
INSERT INTO students (student_id, roll_number, first_name, last_name, email, total_credits, graduation_year, domain_id) VALUES
    ( 1, 'MT2026059',  'Namesh',  'Prakash Prajapat', 'student.login@example.com',   0, 2028, 1),
    ( 2, 'MT2026012',  'Ananya',  'Iyer',             'ananya.iyer@iiitb.example',     0, 2028, 1),
    ( 3, 'MT2026031',  'Rohan',   'Deshmukh',         'rohan.deshmukh@iiitb.example',  0, 2028, 1),
    ( 4, 'MT2026044',  'Meera',   'Krishnan',         'meera.krishnan@iiitb.example',  0, 2028, 1),
    ( 5, 'MT2026077',  'Karthik', 'Reddy',            'karthik.reddy@iiitb.example',   0, 2028, 1),
    ( 6, 'MT2026103',  'Sneha',   'Kulkarni',         'sneha.kulkarni@iiitb.example',  0, 2028, 2),
    ( 7, 'MT2026121',  'Arjun',   'Sharma',           'arjun.sharma@iiitb.example',    0, 2028, 2),
    ( 8, 'IMT2026008', 'Divya',   'Pillai',           'divya.pillai@iiitb.example',    0, 2031, 3),
    ( 9, 'IMT2026019', 'Vikram',  'Joshi',            'vikram.joshi@iiitb.example',    0, 2031, 3),
    (10, 'MT2026140',  'Pooja',   'Bansal',           'pooja.bansal@iiitb.example',    0, 2028, 2);

-- ---------------------------------------------------------------------------
-- courses (all Monsoon 2026)
-- ---------------------------------------------------------------------------
INSERT INTO courses (course_id, course_code, name, description, academic_year, term, credits, capacity) VALUES
    ( 1, 'CSE501',  'Advanced Algorithms',
         'Dynamic programming, greedy methods, graph algorithms, amortised analysis and NP-completeness.', 2026, 'Monsoon', 4, 120),
    ( 2, 'CSE513B', 'Enterprise Software Development',
         'Layered architecture, ORM, REST services, security with OAuth and role based access, testing and deployment of enterprise applications.', 2026, 'Monsoon', 4, 100),
    ( 3, 'CSE521',  'Machine Learning',
         'Supervised and unsupervised learning, model selection, regularisation and evaluation.', 2026, 'Monsoon', 4, 120),
    ( 4, 'CSE523',  'Deep Neural Networks',
         'Feed forward, convolutional and recurrent networks, optimisation and training practice.', 2026, 'Monsoon', 3, 80),
    ( 5, 'CSE531',  'Distributed Systems',
         'Time and ordering, consensus, replication, fault tolerance and distributed storage.', 2026, 'Monsoon', 4, 80),
    ( 6, 'CSE533',  'Database Systems',
         'Relational model, query processing, transactions, concurrency control and recovery.', 2026, 'Monsoon', 4, 100),
    ( 7, 'CSE541',  'Computer Networks',
         'Layered protocols, routing, transport control, congestion handling and network programming.', 2026, 'Monsoon', 3, 90),
    ( 8, 'CSE551',  'Cloud Computing',
         'Virtualisation, containers, orchestration, cloud storage and service design.', 2026, 'Monsoon', 3, 80),
    ( 9, 'CSE561',  'Information Security',
         'Cryptographic primitives, authentication, secure protocols and application security.', 2026, 'Monsoon', 3, 80),
    (10, 'CSE571',  'Data Mining',
         'Pattern mining, clustering, classification and large scale data processing.', 2026, 'Monsoon', 3, 80),
    (11, 'ECE501',  'Digital Signal Processing',
         'Discrete time systems, transforms, filter design and spectral analysis.', 2026, 'Monsoon', 4, 70),
    (12, 'ECE503',  'VLSI Design',
         'CMOS logic, layout, timing analysis and design flow for digital integrated circuits.', 2026, 'Monsoon', 4, 60),
    (13, 'ECE505',  'Embedded Systems',
         'Microcontroller architecture, real time operating systems and hardware software co-design.', 2026, 'Monsoon', 3, 60),
    (14, 'ECE507',  'Wireless Communication',
         'Channel models, modulation, multiple access and modern cellular standards.', 2026, 'Monsoon', 3, 60),
    (15, 'MAT501',  'Probability and Statistics',
         'Random variables, estimation, hypothesis testing and stochastic processes.', 2026, 'Monsoon', 3, 150),
    (16, 'HSS501',  'Research Methods',
         'Framing research questions, reading papers, experiment design and technical writing.', 2026, 'Monsoon', 2, 200);

-- ---------------------------------------------------------------------------
-- course_schedule  (two sessions a week for most courses)
-- ---------------------------------------------------------------------------
INSERT INTO course_schedule (course_id, day, start_time, end_time, room, building) VALUES
    ( 1, 'Monday',    '09:00', '10:30', 'A-101', 'Main Academic Block'),
    ( 1, 'Thursday',  '09:00', '10:30', 'A-101', 'Main Academic Block'),
    ( 2, 'Tuesday',   '10:45', '12:15', 'B-204', 'Technology Block'),
    ( 2, 'Friday',    '10:45', '12:15', 'B-204', 'Technology Block'),
    ( 3, 'Monday',    '10:45', '12:15', 'A-102', 'Main Academic Block'),
    ( 3, 'Thursday',  '10:45', '12:15', 'A-102', 'Main Academic Block'),
    ( 4, 'Tuesday',   '14:00', '15:30', 'B-201', 'Technology Block'),
    ( 4, 'Friday',    '14:00', '15:30', 'B-201', 'Technology Block'),
    ( 5, 'Wednesday', '10:45', '12:15', 'A-103', 'Main Academic Block'),
    ( 5, 'Friday',    '09:00', '10:30', 'A-103', 'Main Academic Block'),
    ( 6, 'Tuesday',   '09:00', '10:30', 'A-101', 'Main Academic Block'),
    ( 6, 'Wednesday', '14:00', '15:30', 'A-101', 'Main Academic Block'),
    ( 7, 'Monday',    '14:00', '15:30', 'B-102', 'Technology Block'),
    ( 7, 'Thursday',  '14:00', '15:30', 'B-102', 'Technology Block'),
    ( 8, 'Wednesday', '15:45', '17:15', 'B-103', 'Technology Block'),
    ( 8, 'Thursday',  '15:45', '17:15', 'B-103', 'Technology Block'),
    ( 9, 'Monday',    '15:45', '17:15', 'A-104', 'Main Academic Block'),
    ( 9, 'Tuesday',   '15:45', '17:15', 'A-104', 'Main Academic Block'),
    (10, 'Tuesday',   '14:00', '15:30', 'A-105', 'Main Academic Block'),
    (10, 'Thursday',  '14:00', '15:30', 'A-105', 'Main Academic Block'),
    (11, 'Monday',    '09:00', '10:30', 'E-201', 'Electronics Block'),
    (11, 'Wednesday', '09:00', '10:30', 'E-201', 'Electronics Block'),
    (12, 'Tuesday',   '10:45', '12:15', 'E-202', 'Electronics Block'),
    (12, 'Thursday',  '10:45', '12:15', 'E-202', 'Electronics Block'),
    (13, 'Wednesday', '10:45', '12:15', 'E-203', 'Electronics Block'),
    (13, 'Friday',    '09:00', '10:30', 'E-203', 'Electronics Block'),
    (14, 'Monday',    '14:00', '15:30', 'E-204', 'Electronics Block'),
    (14, 'Wednesday', '14:00', '15:30', 'E-204', 'Electronics Block'),
    (15, 'Wednesday', '09:00', '10:30', 'A-106', 'Main Academic Block'),
    (15, 'Thursday',  '09:00', '10:30', 'A-106', 'Main Academic Block'),
    (16, 'Saturday',  '10:00', '12:00', 'Auditorium', 'Main Academic Block');

-- ---------------------------------------------------------------------------
-- specialisation
-- ---------------------------------------------------------------------------
INSERT INTO specialisation (specialisation_id, code, name, description, credits_required) VALUES
    (1, 'THS', 'Theory & Systems',
        'Algorithms, distributed systems, databases, networks and software engineering.', 20),
    (2, 'DSC', 'Data Science',
        'Machine learning, data mining and statistical methods.', 20),
    (3, 'SPC', 'Signal Processing & Communications',
        'Signal processing, wireless and communication systems.', 20),
    (4, 'VES', 'VLSI & Embedded Systems',
        'Digital design, VLSI and embedded system development.', 20);

-- ---------------------------------------------------------------------------
-- specialisation_course (a course may count towards more than one
-- specialisation; HSS501 counts towards none)
-- ---------------------------------------------------------------------------
INSERT INTO specialisation_course (specialisation_id, course_id) VALUES
    (1,  1), (1,  2), (1,  5), (1,  6), (1,  7), (1,  8), (1,  9),
    (2,  3), (2,  4), (2,  6), (2, 10), (2, 15),
    (3, 11), (3, 14), (3, 15),
    (4, 12), (4, 13), (4, 11);

-- ---------------------------------------------------------------------------
-- faculty_courses (Machine Learning is co-taught)
-- ---------------------------------------------------------------------------
INSERT INTO faculty_courses (faculty_id, course_id) VALUES
    ( 6,  1),
    ( 7,  2),
    ( 8,  3), ( 9,  3),
    ( 9,  4),
    (10,  5),
    (11,  6),
    (12,  7),
    (10,  8),
    (11,  9),
    ( 9, 10),
    (13, 11),
    (14, 12),
    (14, 13),
    (13, 14),
    (15, 15),
    (15, 16);

-- ---------------------------------------------------------------------------
-- student_courses
--   1 Namesh   : 5 courses, no clashes
--   3 Rohan    : CSE501 and MAT501 both meet Thursday 09:00 (clash on purpose,
--                it shows the clash warning in the timetable)
--   4 Meera    : newly admitted, nothing selected yet (empty timetable)
-- ---------------------------------------------------------------------------
INSERT INTO student_courses (student_id, course_id) VALUES
    (1,  1), (1,  2), (1,  3), (1,  7), (1,  9),
    (2,  2), (2,  4), (2,  5), (2,  6), (2,  8),
    (3,  1), (3, 15), (3,  3), (3, 10),
    (5,  1), (5,  2), (5,  3), (5,  5), (5,  6), (5,  8),
    (6, 11), (6, 12), (6, 13), (6, 14),
    (7, 11), (7, 12), (7, 14), (7,  9), (7, 16),
    (8,  1), (8,  6), (8,  8), (8,  9), (8, 16),
    (9,  2), (9,  7), (9,  5), (9,  8),
    (10, 11), (10, 13), (10, 14), (10, 16);

-- ---------------------------------------------------------------------------
-- The rows above were inserted with explicit ids, so move every identity
-- sequence past the largest id in use. Without this the next normal INSERT
-- would try id 1 again and fail.
-- ---------------------------------------------------------------------------
SELECT setval(pg_get_serial_sequence('departments',           'department_id'),      (SELECT MAX(department_id)      FROM departments));
SELECT setval(pg_get_serial_sequence('employees',             'employee_id'),        (SELECT MAX(employee_id)        FROM employees));
SELECT setval(pg_get_serial_sequence('domains',               'domain_id'),          (SELECT MAX(domain_id)          FROM domains));
SELECT setval(pg_get_serial_sequence('students',              'student_id'),         (SELECT MAX(student_id)         FROM students));
SELECT setval(pg_get_serial_sequence('courses',               'course_id'),          (SELECT MAX(course_id)          FROM courses));
SELECT setval(pg_get_serial_sequence('specialisation',        'specialisation_id'),  (SELECT MAX(specialisation_id)  FROM specialisation));
SELECT setval(pg_get_serial_sequence('course_schedule',       'schedule_id'),        (SELECT MAX(schedule_id)        FROM course_schedule));
SELECT setval(pg_get_serial_sequence('specialisation_course', 'id'),                 (SELECT MAX(id)                 FROM specialisation_course));
SELECT setval(pg_get_serial_sequence('faculty_courses',       'id'),                 (SELECT MAX(id)                 FROM faculty_courses));
SELECT setval(pg_get_serial_sequence('student_courses',       'id'),                 (SELECT MAX(id)                 FROM student_courses));
