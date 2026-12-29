import { useContext } from "react";
import { AuthContext } from "../context/AuthContext.jsx";
import { StudentContext } from "../context/StudentContext.jsx";
import { useNavigate } from "react-router-dom";

function Dashboard() {
    const { user, logout } = useContext(AuthContext);
    const { students, courses } = useContext(StudentContext);

    const navigate = useNavigate();

    const student = students.find(
        (item) => item.id === user.studentId
    );

    function handleLogout() {
        logout();
        navigate("/login", { replace: true });
    }

    return (
        <section className="section">
            <h1>Student Dashboard</h1>

            <p className="success">Login Successful!</p>

            <h2>Welcome, {user.name}</h2>

            <div className="info-card">
                <p><strong>Student ID:</strong> {user.studentId}</p>
                <p><strong>Email:</strong> {user.email}</p>
                <p><strong>Department:</strong> {student?.department}</p>
                <p><strong>Authentication:</strong> Authenticated</p>
                <p><strong>Available Courses:</strong> {courses.length}</p>
            </div>

            <p>
                <button onClick={handleLogout}>Logout</button>
            </p>
        </section>
    );
}

export default Dashboard;