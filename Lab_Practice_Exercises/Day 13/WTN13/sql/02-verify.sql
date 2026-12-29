CREATE TEMPORARY TABLE students (id VARCHAR(36) PRIMARY KEY, student_name VARCHAR(100), department VARCHAR(60));
CREATE TEMPORARY TABLE courses (id VARCHAR(36) PRIMARY KEY, course_name VARCHAR(100));
CREATE TEMPORARY TABLE marks (id VARCHAR(36) PRIMARY KEY, student_id VARCHAR(36), course_id VARCHAR(36), marks INT);
INSERT INTO students VALUES ('1','Ravi','CSE'),('2','Asha','CSE'),('3','Meera','ECE');
INSERT INTO courses VALUES ('a','Java'),('b','SQL');
INSERT INTO marks VALUES ('x','1','a',75),('y','2','a',95),('z','1','b',85);

-- Q1 List students in CSE
SELECT student_name FROM students WHERE department='CSE' ORDER BY student_name;

-- Q2 Show scores above 80
SELECT s.student_name, c.course_name, m.marks FROM marks m JOIN students s ON s.id=m.student_id JOIN courses c ON c.id=m.course_id WHERE m.marks>80 ORDER BY m.marks DESC;

-- Q3 Average marks by course
SELECT c.course_name, ROUND(AVG(m.marks),2) FROM courses c JOIN marks m ON c.id=m.course_id GROUP BY c.id,c.course_name ORDER BY c.course_name;

-- Q4 Students without marks
SELECT s.student_name FROM students s LEFT JOIN marks m ON m.student_id=s.id WHERE m.id IS NULL ORDER BY s.student_name;

-- Q5 Count students by department
SELECT department, COUNT(*) FROM students GROUP BY department ORDER BY department;
