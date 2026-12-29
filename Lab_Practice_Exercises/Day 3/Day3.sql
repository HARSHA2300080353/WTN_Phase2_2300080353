SHOW DATABASES;

USE studentadvanceddb;


USE studentadvanceddb;

SHOW TABLES;

SELECT * FROM students;




USE studentadvanceddb;

SELECT * FROM students WHERE marks > 90;

SELECT * FROM students WHERE department = 'CSE';

SELECT AVG(marks) AS average_marks FROM students;
