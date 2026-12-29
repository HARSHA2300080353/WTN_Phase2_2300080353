USE studentdb;  #1

SHOW TABLES;  #2

DESCRIBE students;  #3

SELECT * FROM students; #4

SELECT * FROM students   #5
WHERE department = 'AI & DS';

SELECT * FROM students    #6
WHERE student_name = 'Harsha';

SELECT * FROM students   #7
WHERE marks > 90;

SELECT * FROM students  #8
WHERE student_id = 3;