--- Возраст студента не меньше 16
ALTER TABLE student
ADD CONSTRAINT student_age_check
CHECK (age >= 16);


-- Имя студента
ALTER TABLE student
ALTER COLUMN name SET NOT NULL;

ALTER TABLE student
ADD CONSTRAINT student_name
UNIQUE (name);


-- Возраст по умолчанию
ALTER TABLE student
ALTER COLUMN age
SET DEFAULT 20;


-- Название и цвет факультета
ALTER TABLE faculty
ADD CONSTRAINT faculty_name
UNIQUE (name, color);