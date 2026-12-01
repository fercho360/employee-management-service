-- Seed data for the H2 dev profile only (3 sample employees).
-- The mysql profile disables SQL init (see application-mysql.yml).

INSERT INTO employees (first_name, middle_name, paternal_last_name, maternal_last_name, age, gender, birth_date, position, created_at, active)
VALUES ('Carlos', 'Andres', 'Ramirez', 'Lopez', 34, 'MALE', '1991-05-14', 'Backend Developer', CURRENT_TIMESTAMP, true);

INSERT INTO employees (first_name, middle_name, paternal_last_name, maternal_last_name, age, gender, birth_date, position, created_at, active)
VALUES ('Mariana', NULL, 'Gonzalez', 'Torres', 29, 'FEMALE', '1996-08-22', 'Full Stack Developer', CURRENT_TIMESTAMP, true);

INSERT INTO employees (first_name, middle_name, paternal_last_name, maternal_last_name, age, gender, birth_date, position, created_at, active)
VALUES ('Diego', 'Alejandro', 'Fernandez', 'Ruiz', 41, 'MALE', '1984-02-03', 'Tech Lead', CURRENT_TIMESTAMP, false);
