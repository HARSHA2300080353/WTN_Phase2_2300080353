import StudentCard from "./StudentCard.jsx";

function StudentList() {
    const students = [
        {
            id: "STU1001",
            name: "Rahul Sharma",
            department: "CSE",
            email: "rahul@example.com",
            marks: 85
        },
        {
            id: "STU1002",
            name: "Priya Reddy",
            department: "AI & DS",
            email: "priya@example.com",
            marks: 92
        },
        {
            id: "STU1003",
            name: "Arjun Kumar",
            department: "ECE",
            email: "arjun@example.com",
            marks: 78
        },
        {
            id: "STU1004",
            name: "Sneha Patel",
            department: "IT",
            email: "sneha@example.com",
            marks: 88
        },
        {
            id: "STU1005",
            name: "Kiran Verma",
            department: "CSE",
            email: "kiran@example.com",
            marks: 74
        }
    ];

    return (
        <section className="section">
            <h2>Student List</h2>

            <div className="student-grid">
                {students.map((student) => (
                    <StudentCard
                        key={student.id}
                        student={student}
                    />
                ))}
            </div>
        </section>
    );
}

export default StudentList;