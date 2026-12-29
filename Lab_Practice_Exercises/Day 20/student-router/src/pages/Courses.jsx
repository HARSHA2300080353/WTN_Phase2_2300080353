import { useContext } from "react";
import { StudentContext } from "../context/StudentContext.jsx";

function Courses() {
    const { courses } = useContext(StudentContext);

    return (
        <section className="section">
            <h1>Available Courses</h1>

            <p>Total Courses: {courses.length}</p>

            <div className="card-grid">
                {courses.map((course) => (
                    <div className="info-card" key={course.id}>
                        <h3>{course.name}</h3>
                        <p>Course ID: {course.id}</p>
                        <p>Duration: {course.duration}</p>
                    </div>
                ))}
            </div>
        </section>
    );
}

export default Courses;