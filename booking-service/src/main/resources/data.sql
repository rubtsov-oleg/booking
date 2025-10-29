INSERT INTO users (id, username, email, password, role, created_at, updated_at)
VALUES 
    ('00000000-0000-0000-0000-000000000001', 'admin', 'admin@hotel.com', '$2a$10$NJYr9x6M2.kxfV5ygtY4dOoTuQ52V/h7m6gsvnfY3PBs045Vg26ye', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;
