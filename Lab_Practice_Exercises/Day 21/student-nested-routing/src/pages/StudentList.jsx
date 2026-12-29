import { Link } from "react-router-dom";
import students from "../data/students.js";

function StudentList() {
    return (
        <div className="route-content">
            <h2>Student List</h2>

            <div className="card-grid">
                {students.map((student) => (
                    <div className="info-card" key={student.id}>
                        <h3>{student.name}</h3>

                        <p>Student ID: {student.id}</p>
                        <p>Department: {student.department}</p>

                        <Link
                            className="button"
                            to={`/students/${student.id}`}
                        >
                            View Details
                        </Link>
                    </div>
                ))}
            </div>
        </div>
    );
}

export default StudentList;