import { Student } from "./Student";

const students: Student[] = [

    new Student(101, "Rahul Sharma", "CSE", 85),

    new Student(102, "Priya Reddy", "AI & DS", 92),

    new Student(103, "Arjun Kumar", "ECE", 76),

    new Student(104, "Sneha Rao", "IT", 35),

    new Student(105, "Kiran Patel", "CSE", 88)

];

console.log("=== Student Management List ===");

const studentRecords = students.map(student => ({

    ID: student.studentId,

    Name: student.studentName,

    Department: student.department,

    Marks: student.marks,

    Result: student.getResult()

}));

console.table(studentRecords);

console.log("Total Students:", students.length);

const passedStudents = students.filter(
    student => student.getResult() === "Pass"
);

const failedStudents = students.filter(
    student => student.getResult() === "Fail"
);

console.log("Passed Students:", passedStudents.length);

console.log("Failed Students:", failedStudents.length);