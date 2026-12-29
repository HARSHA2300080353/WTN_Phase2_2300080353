export {};

// Variables and Data Types

let studentId: number = 101;
let studentName: string = "Rahul Sharma";
let department: string = "CSE";
let isActive: boolean = true;
const collegeName: string = "ABC University";

console.log("=== Variables and Data Types ===");

console.log("Student ID:", studentId);
console.log("Student Name:", studentName);
console.log("Department:", department);
console.log("Active:", isActive);
console.log("College:", collegeName);


// Arrays

let marks: number[] = [85, 90, 78, 92, 88];

let subjects: string[] = [
    "Java",
    "Python",
    "Database",
    "Web Development",
    "TypeScript"
];

console.log("\n=== Arrays ===");

console.log("Marks:", marks);
console.log("Subjects:", subjects);


// Functions

function calculateTotal(values: number[]): number {
    return values.reduce((total, mark) => total + mark, 0);
}

function calculateAverage(values: number[]): number {
    return calculateTotal(values) / values.length;
}

let total: number = calculateTotal(marks);
let average: number = calculateAverage(marks);

console.log("\n=== Functions ===");

console.log("Total Marks:", total);
console.log("Average Marks:", average);


// Loops

console.log("\n=== For Loop ===");

for (let i = 0; i < subjects.length; i++) {
    console.log(subjects[i] + ": " + marks[i]);
}

console.log("\n=== For Of Loop ===");

for (let mark of marks) {
    console.log(mark);
}

console.log("\n=== While Loop ===");

let count: number = 1;

while (count <= 5) {
    console.log(count);
    count++;
}


// Conditions

console.log("\n=== Conditions ===");

if (average >= 75) {
    console.log("Grade: Distinction");
} else if (average >= 60) {
    console.log("Grade: First Class");
} else if (average >= 40) {
    console.log("Grade: Pass");
} else {
    console.log("Grade: Fail");
}

console.log(
    "Result:",
    marks.every(mark => mark >= 40) ? "Pass" : "Fail"
);