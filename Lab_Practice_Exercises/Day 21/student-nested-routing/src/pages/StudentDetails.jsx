import { useParams, useNavigate } from "react-router-dom";
import students from "../data/students.js";

function StudentDetails() {
    const { studentId } = useParams();

    const navigate = useNavigate();

    const student = students.find(
        (item) => item.id === studentId
    );

    if (!student) {
        return (
            <div className="route-content">
                <h2>Student Not Found</h2>

                <button onClick={() => navigate("/students")}>
                    Back to Students
                </button>
            </div>
        );
    }

    return (
        <div className="route-content">
            <h2>Student Details</h2>

            <div className="info-card">
                <p><strong>Student ID:</strong> {student.id}</p>
                <p><strong>Name:</strong> {student.name}</p>
                <p><strong>Department:</strong> {student.department}</p>
                <p><strong>Email:</strong> {student.email}</p>
                <p><strong>Marks:</strong> {student.marks}</p>
            </div>

            <p>
                <button onClick={() => navigate("/students")}>
                    Back to Students
                </button>
            </p>
        </div>
    );
}

export default StudentDetails;