INSERT INTO recruitment_users
    (id, email, password_hash, display_name, role, status, created_at, updated_at,
     last_login_at, password_change_at, mfa_enabled, version)
SELECT
    1, 'admin@reqify.local', '$2a$12$5ZePBbIwPpm0B2o0rKztEuHgG0BUqipFUWnWKL7e9AJaHdH8LLnZm', 'Reqify Administrator',
    'ADMINISTRATOR', 'ACTIVE', TIMESTAMP '2026-01-01 09:00:00',
    TIMESTAMP '2026-01-01 09:00:00', NULL, NULL, FALSE, 0
WHERE NOT EXISTS (SELECT 1 FROM recruitment_users WHERE id = 1);

INSERT INTO recruitment_users
    (id, email, password_hash, display_name, role, status, created_at, updated_at,
     last_login_at, password_change_at, mfa_enabled, version)
SELECT
    2, 'recruiter@reqify.local', '$2a$12$5ZePBbIwPpm0B2o0rKztEuHgG0BUqipFUWnWKL7e9AJaHdH8LLnZm', 'Default Recruiter',
    'RECRUITER', 'ACTIVE', TIMESTAMP '2026-01-01 09:00:00',
    TIMESTAMP '2026-01-01 09:00:00', NULL, NULL, FALSE, 0
WHERE NOT EXISTS (SELECT 1 FROM recruitment_users WHERE id = 2);

INSERT INTO candidate
    (id, anonymous_reference, professional_summary, total_experience_months, created_at, updated_at, version)
SELECT
    1, 'CAN-0001', 'Java developer interested in backend engineering.',
    36, TIMESTAMP '2026-01-01 09:00:00', TIMESTAMP '2026-01-01 09:00:00', 0
WHERE NOT EXISTS (SELECT 1 FROM candidate WHERE id = 1);

INSERT INTO candidate
    (id, anonymous_reference, professional_summary, total_experience_months, created_at, updated_at, version)
SELECT
    2, 'CAN-0002', 'Full-stack developer with cloud experience.',
    48, TIMESTAMP '2026-01-02 09:00:00', TIMESTAMP '2026-01-02 09:00:00', 0
WHERE NOT EXISTS (SELECT 1 FROM candidate WHERE id = 2);

INSERT INTO vacancy
    (id, reference, title, department, location, status, hiring_manager_id, closing_date, version)
SELECT
    1, 'REQ-0001', 'Java Backend Developer', 'Engineering', 'Remote',
    'OPEN', 1, DATE '2026-12-31', 0
WHERE NOT EXISTS (SELECT 1 FROM vacancy WHERE id = 1);

INSERT INTO vacancy
    (id, reference, title, department, location, status, hiring_manager_id, closing_date, version)
SELECT
    2, 'REQ-0002', 'Full-stack Developer', 'Product', 'Zagreb',
    'OPEN', 2, DATE '2026-12-31', 0
WHERE NOT EXISTS (SELECT 1 FROM vacancy WHERE id = 2);

INSERT INTO vacancy_stage
    (id, vacancy_id, stage_key, display_order, owner_role, terminal)
SELECT 1, 1, 'applied', 1, 'RECRUITER', FALSE
WHERE NOT EXISTS (SELECT 1 FROM vacancy_stage WHERE id = 1);

INSERT INTO vacancy_stage
    (id, vacancy_id, stage_key, display_order, owner_role, terminal)
SELECT 2, 2, 'applied', 1, 'RECRUITER', FALSE
WHERE NOT EXISTS (SELECT 1 FROM vacancy_stage WHERE id = 2);

INSERT INTO application
    (id, reference, candidate_id, vacancy_id, current_stage_id, status, created_at, withdrawn_at, closed_at, version)
SELECT
    1, 'APP-0001', 1, 1, 1, 'ACTIVE',
    TIMESTAMP '2026-01-03 09:00:00', NULL, NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM application WHERE id = 1);

INSERT INTO application
    (id, reference, candidate_id, vacancy_id, current_stage_id, status, created_at, withdrawn_at, closed_at, version)
SELECT
    2, 'APP-0002', 2, 2, 2, 'ACTIVE',
    TIMESTAMP '2026-01-04 09:00:00', NULL, NULL, 0
WHERE NOT EXISTS (SELECT 1 FROM application WHERE id = 2);
