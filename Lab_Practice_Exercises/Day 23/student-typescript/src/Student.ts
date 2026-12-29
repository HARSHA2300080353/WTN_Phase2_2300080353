export class Student {

    studentId: number;
    studentName: string;
    department: string;
    marks: number;

    constructor(
        studentId: number,
        studentName: string,
        department: string,
        marks: number
    ) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.marks = marks;
    }

    getResult(): string {
        return this.marks >= 40 ? "Pass" : "Fail";
    }

    displayDetails(): void {
        console.log("Student ID:", this.studentId);
        console.log("Student Name:", this.studentName);
        console.log("Department:", this.department);
        console.log("Marks:", this.marks);
        console.log("Result:", this.getResult());
    }
}