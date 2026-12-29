import { Student } from "./Student";

class GraduateStudent extends Student {

    specialization: string;

    constructor(
        studentId: number,
        studentName: string,
        department: string,
        marks: number,
        specialization: string
    ) {
        super(studentId, studentName, department, marks);

        this.specialization = specialization;
    }

    override displayDetails(): void {
        super.displayDetails();

        console.log(
            "Specialization:",
            this.specialization
        );
    }
}

const graduateStudent = new GraduateStudent(
    102,
    "Priya Reddy",
    "CSE",
    92,
    "Artificial Intelligence"
);

console.log("=== Inheritance Example ===");

graduateStudent.displayDetails();