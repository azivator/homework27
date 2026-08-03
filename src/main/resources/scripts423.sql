-- 1. Все студенты вместе с названием факультета
SELECT
    s.name,
    s.age,
    f.name AS faculty_name
FROM student s
INNER JOIN faculty f
ON s.faculty_id = f.id;

-- 2. Только студенты, у которых есть аватар
SELECT
    s.*
FROM student s
INNER JOIN avatar a
ON s.id = a.student_id;