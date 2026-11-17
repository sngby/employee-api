CREATE SEQUENCE employee_number_seq
START WITH 1001
INCREMENT BY 1;

ALTER TABLE employees
ADD COLUMN employee_number VARCHAR(20);

UPDATE employees
SET employee_number = 'EMP' || nextval('employee_number_seq');

ALTER TABLE employees
ALTER COLUMN employee_number
SET DEFAULT ('EMP' || nextval('employee_number_seq'));

ALTER TABLE employees
ALTER COLUMN employee_number SET NOT NULL;

ALTER TABLE employees
ADD CONSTRAINT uk_employees_employee_number
UNIQUE (employee_number);


