-- =====================================================================
-- Academic ERP - Slice 8.4 Placement Add Offer
-- insert_data.sql : seed / sample data
-- Run after alter_tables.sql
--
-- IMPORTANT: replace the two placeholder emails below with the Google
-- accounts you will use for the demo (Admin = Outreach employee).
-- =====================================================================

USE academic_erp;

INSERT INTO departments (name, capacity) VALUES
    ('Admin',    20),
    ('Accounts', 15),
    ('Outreach', 10);

-- Outreach employee  -> ADMIN role (can create offers)
-- Other employee     -> USER role  (view only)
INSERT INTO employees (first_name, last_name, email, title, photograph_path, department_id) VALUES
    ('Outreach', 'Admin', 'jaybhagat02701@gmail.com', 'Placement Officer', NULL,
        (SELECT department_id FROM departments WHERE name = 'Outreach')),
    ('Normal',   'User',  'jaybhagat412@gmail.com',    'Accountant',        NULL,
        (SELECT department_id FROM departments WHERE name = 'Accounts'));

INSERT INTO domains (program, batch, capacity, qualification) VALUES
    ('M.Tech CSE',  2025, 120, 'B.Tech / B.E. in CSE or related'),
    ('M.Tech ECE',  2025,  60, 'B.Tech / B.E. in ECE or related'),
    ('iMTech CSE',  2025, 150, '12th with PCM'),
    ('iMTech ECE',  2025,  80, '12th with PCM'),
    ('M.Sc Digital Society', 2025, 40, 'Any graduate degree');

INSERT INTO specialisation (code, name, description, year, credits_required) VALUES
    ('TS', 'Theory & Systems',         'Algorithms, systems, compilers',        2025, 20),
    ('DS', 'Data Science',             'Machine learning and data analytics',   2025, 20),
    ('NC', 'Networking & Communication','Networks, wireless, communication',    2025, 20),
    ('VD', 'VLSI Design',              'VLSI and embedded systems',             2025, 20),
    ('SE', 'Software Engineering',     'Enterprise and software engineering',   2025, 20);

INSERT INTO organisations (name, address) VALUES
    ('Google',    'Bagmane Tech Park, Bengaluru'),
    ('Microsoft', 'Prestige Ferns Galaxy, Bengaluru'),
    ('Infosys',   'Electronic City, Bengaluru'),
    ('Qualcomm',  'Manyata Tech Park, Bengaluru');

-- ---------------------------------------------------------------------
-- Sample offers showing every "multiple or none" combination
-- ---------------------------------------------------------------------

-- 1) Google: 2 domains, 2 specialisations, min grade 8.0
INSERT INTO placement (organisation_id, profile, description, intake, minimum_grade) VALUES
    ((SELECT id FROM organisations WHERE name = 'Google'),
     'Software Engineer', 'Backend and distributed systems', 5, 8.00);
SET @p1 = LAST_INSERT_ID();
INSERT INTO placement_filter (placement_id, domain_id, specialisation_id) VALUES
    (@p1, (SELECT domain_id FROM domains WHERE program = 'M.Tech CSE' AND batch = 2025), NULL),
    (@p1, (SELECT domain_id FROM domains WHERE program = 'iMTech CSE' AND batch = 2025), NULL),
    (@p1, NULL, (SELECT specialisation_id FROM specialisation WHERE code = 'TS')),
    (@p1, NULL, (SELECT specialisation_id FROM specialisation WHERE code = 'DS'));

-- 2) Infosys: open to all domains & specialisations, no minimum grade
INSERT INTO placement (organisation_id, profile, description, intake, minimum_grade) VALUES
    ((SELECT id FROM organisations WHERE name = 'Infosys'),
     'Systems Engineer', 'Mass recruitment drive', 50, NULL);

-- 3) Qualcomm: ECE domains only, any specialisation, min grade 7.5
INSERT INTO placement (organisation_id, profile, description, intake, minimum_grade) VALUES
    ((SELECT id FROM organisations WHERE name = 'Qualcomm'),
     'Hardware Engineer', 'SoC design and verification', 4, 7.50);
SET @p3 = LAST_INSERT_ID();
INSERT INTO placement_filter (placement_id, domain_id, specialisation_id) VALUES
    (@p3, (SELECT domain_id FROM domains WHERE program = 'M.Tech ECE' AND batch = 2025), NULL),
    (@p3, (SELECT domain_id FROM domains WHERE program = 'iMTech ECE' AND batch = 2025), NULL);
