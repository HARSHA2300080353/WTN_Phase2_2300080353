function StudentCard({ student }) {
    return (
        <div className="student-card">
            <h3>{student.name}</h3>

            <p><strong>Student ID:</strong> {student.id}</p>
            <p><strong>Department:</strong> {student.department}</p>
            <p><strong>Email:</strong> {student.email}</p>
            <p><strong>Marks:</strong> {student.marks}</p>
        </div>
    );
}

export default StudentCard;