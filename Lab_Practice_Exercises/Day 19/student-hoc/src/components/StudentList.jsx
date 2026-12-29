function StudentList() {
    const students = [
        { id: "STU1001", name: "Rahul Sharma", department: "CSE" },
        { id: "STU1002", name: "Priya Reddy", department: "AI & DS" },
        { id: "STU1003", name: "Arjun Kumar", department: "ECE" }
    ];

    return (
        <div className="list-card">
            <h3>Student List</h3>

            {students.map((student) => (
                <div className="record" key={student.id}>
                    <strong>{student.name}</strong>
                    <p>{student.id} | {student.department}</p>
                </div>
            ))}
        </div>
    );
}

export default StudentList;