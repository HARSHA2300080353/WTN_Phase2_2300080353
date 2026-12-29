SELECT student_name FROM students WHERE department='CSE' ORDER BY student_name;
SELECT s.student_name, c.course_name, m.marks FROM marks m JOIN students s ON s.id=m.student_id JOIN courses c ON c.id=m.course_id WHERE m.marks>80 ORDER BY m.marks DESC;
SELECT c.course_name, ROUND(AVG(m.marks),2) FROM courses c JOIN marks m ON c.id=m.course_id GROUP BY c.id,c.course_name ORDER BY c.course_name;
SELECT s.student_name FROM students s LEFT JOIN marks m ON m.student_id=s.id WHERE m.id IS NULL ORDER BY s.student_name;
SELECT department, COUNT(*) FROM students GROUP BY department ORDER BY department;
SELECT * FROM registrations ORDER BY received_at DESC;
