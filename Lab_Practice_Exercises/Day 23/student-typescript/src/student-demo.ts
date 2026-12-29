import { Student } from "./Student";

const student = new Student(
    101,
    "Rahul Sharma",
    "CSE",
    85
);

console.log("=== Student Class Details ===");

student.displayDetails();