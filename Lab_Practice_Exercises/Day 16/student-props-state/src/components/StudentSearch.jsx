import { useState } from "react";
import StudentCard from "./StudentCard.jsx";

function StudentSearch() {
    const [search, setSearch] = useState("");

    const students = [
        {
            id: "STU1001",
            name: "Rahul Sharma",
            department: "CSE",
            marks: 85
        },
        {
            id: "STU1002",
            name: "Priya Reddy",
            department: "AI & DS",
            marks: 92
        },
        {
            id: "STU1003",
            name: "Arjun Kumar",
            department: "ECE",
            marks: 78
        },
        {
            id: "STU1004",
            name: "Sneha Patel",
            department: "IT",
            marks: 88
        },
        {
            id: "STU1005",
            name: "Kiran Verma",
            department: "CSE",
            marks: 74
        }
    ];

    const searchText = search.trim().toLowerCase();

    const filteredStudents = students.filter((student) =>
        student.name.toLowerCase().includes(searchText) ||
        student.id.toLowerCase().includes(searchText) ||
        student.department.toLowerCase().includes(searchText)
    );

    return (
        <section className="section">
            <h2>Student Search Application</h2>

            <input
                type="text"
                placeholder="Search by name, ID or department"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
            />

            <p>Students Found: {filteredStudents.length}</p>

            <div className="student-grid">
                {filteredStudents.map((student) => (
                    <StudentCard
                        key={student.id}
                        studentId={student.id}
                        studentName={student.name}
                        department={student.department}
                        marks={student.marks}
                    />
                ))}
            </div>

            {filteredStudents.length === 0 && (
                <p className="fail">No students found.</p>
            )}
        </section>
    );
}

export default StudentSearch;