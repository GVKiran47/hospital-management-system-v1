-- Sample local development seed data (enabled only when SQL_INIT_MODE=always)
-- Replace the placeholder BCrypt password hashes before any real deployment.

-- ========================
-- USERS
-- ========================
INSERT INTO app_user (username, password, provider_id)
VALUES
    ('admin',
     '$2a$10$Dow1RzKp1cG4G0r2E0F5QeX4Q0J6Qn1A9f2R9XjZB1yZPpYFjE6Hu',
     'local'),
    ('rahul',
     '$2a$10$Dow1RzKp1cG4G0r2E0F5QeX4Q0J6Qn1A9f2R9XjZB1yZPpYFjE6Hu',
     'local'),
    ('ananya',
     '$2a$10$Dow1RzKp1cG4G0r2E0F5QeX4Q0J6Qn1A9f2R9XjZB1yZPpYFjE6Hu',
     'local'),
    ('vikram',
     '$2a$10$Dow1RzKp1cG4G0r2E0F5QeX4Q0J6Qn1A9f2R9XjZB1yZPpYFjE6Hu',
     'local'),
    ('priya',
     '$2a$10$Dow1RzKp1cG4G0r2E0F5QeX4Q0J6Qn1A9f2R9XjZB1yZPpYFjE6Hu',
     'local'),
    ('kiran',
     '$2a$10$Dow1RzKp1cG4G0r2E0F5QeX4Q0J6Qn1A9f2R9XjZB1yZPpYFjE6Hu',
     'local')
ON CONFLICT (username) DO NOTHING;


-- ========================
-- USER ROLES
-- ========================
INSERT INTO user_roles (user_id, role)
SELECT u.id, r.role
FROM app_user u
JOIN (VALUES
    ('admin',  'ADMIN'),
    ('rahul',  'DOCTOR'),
    ('ananya', 'DOCTOR'),
    ('vikram', 'PATIENT'),
    ('priya',  'PATIENT'),
    ('kiran',  'PATIENT')
) AS r(username, role) ON u.username = r.username
WHERE NOT EXISTS (
    SELECT 1 FROM user_roles ur
    WHERE ur.user_id = u.id AND ur.role = r.role
);


-- ========================
-- DOCTORS
-- ========================
INSERT INTO doctor (user_id, name, specialization, email)
VALUES
    (
        (SELECT id FROM app_user WHERE username = 'rahul'),
        'Dr. Rahul Verma',
        'Cardiology',
        'rahul@hospital.com'
    ),
    (
        (SELECT id FROM app_user WHERE username = 'ananya'),
        'Dr. Ananya Sharma',
        'Neurology',
        'ananya@hospital.com'
    )
ON CONFLICT (user_id) DO NOTHING;


-- ========================
-- PATIENTS
-- ========================
INSERT INTO patient (user_id, name, birth_date, email, gender, created_at, blood_group)
VALUES
    (
        (SELECT id FROM app_user WHERE username = 'vikram'),
        'Vikram Reddy',
        '1998-05-12',
        'vikram@example.com',
        'Male',
        NOW(),
        'O_POSITIVE'
    ),
    (
        (SELECT id FROM app_user WHERE username = 'priya'),
        'Priya Mehta',
        '2001-08-22',
        'priya@example.com',
        'Female',
        NOW(),
        'A_POSITIVE'
    ),
    (
        (SELECT id FROM app_user WHERE username = 'kiran'),
        'Kiran Kumar',
        '1995-03-15',
        'kiran@example.com',
        'Male',
        NOW(),
        'B_POSITIVE'
    )
ON CONFLICT (user_id) DO NOTHING;
