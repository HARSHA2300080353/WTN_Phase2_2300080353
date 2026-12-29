function StudentCard({ studentId, studentName, department, marks }) {
    return (
        <div className="student-card">
            <h3>{studentName}</h3>

            <p><strong>Student ID:</strong> {studentId}</p>
            <p><strong>Department:</strong> {department}</p>
            <p><strong>Marks:</strong> {marks}</p>
        </div>
    );
}

export default StudentCard;