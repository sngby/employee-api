ALTER TABLE employees
DROP CONSTRAINT uk_employees_email;

CREATE UNIQUE INDEX uk_employees_email_ci
ON employees (LOWER(email));