import { useContext } from "react";
import { StudentContext } from "../context/StudentContext.jsx";

function Student() {
    const { students } = useContext(StudentContext);

    return (
        <section className="section">
            <h1>Student Information</h1>

            <p>Total Students: {students.length}</p>

            <div className="card-grid">
                {students.map((student) => (
                    <div className="info-card" key={student.id}>
                        <h3>{student.name}</h3>
                        <p>Student ID: {student.id}</p>
                        <p>Department: {student.department}</p>
                    </div>
                ))}
            </div>
        </section>
    );
}

export default Student;