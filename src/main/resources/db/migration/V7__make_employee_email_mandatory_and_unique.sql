ALTER TABLE employees
ALTER COLUMN email SET NOT NULL;

ALTER TABLE employees
ADD CONSTRAINT uk_employees_email UNIQUE (email);