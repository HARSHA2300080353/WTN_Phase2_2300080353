export {};

interface StudentDetails {

    studentId: number;
    studentName: string;
    department: string;
    email: string;

    displayDetails(): void;
}

class CollegeStudent implements StudentDetails {

    constructor(
        public studentId: number,
        public studentName: string,
        public department: string,
        public email: string
    ) {}

    displayDetails(): void {

        console.log("Student ID:", this.studentId);

        console.log("Student Name:", this.studentName);

        console.log("Department:", this.department);

        console.log("Email:", this.email);
    }
}

const student: StudentDetails = new CollegeStudent(
    103,
    "Arjun Kumar",
    "ECE",
    "arjun@example.com"
);

console.log("=== Interface Example ===");

student.displayDetails();