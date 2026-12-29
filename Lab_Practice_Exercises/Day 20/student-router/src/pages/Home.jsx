import { useContext } from "react";
import { Link } from "react-router-dom";
import { StudentContext } from "../context/StudentContext.jsx";

function Home() {
    const { students, courses } = useContext(StudentContext);

    return (
        <section className="section">
            <h1>Welcome to Student Management System</h1>

            <p>
                Manage student information and explore available courses.
            </p>

            <div className="card-grid">
                <div className="info-card">
                    <h3>Total Students</h3>
                    <h2>{students.length}</h2>
                </div>

                <div className="info-card">
                    <h3>Total Courses</h3>
                    <h2>{courses.length}</h2>
                </div>
            </div>

            <p>
                <Link to="/student" className="button">
                    View Students
                </Link>
            </p>
        </section>
    );
}

export default Home;