import { useNavigate } from "react-router-dom";

function Home() {
    const navigate = useNavigate();

    return (
        <section className="section route-content">
            <h1>Student Management System</h1>

            <p>
                Welcome to the Student Management Routing Application.
            </p>

            <button onClick={() => navigate("/students")}>
                View Students
            </button>
        </section>
    );
}

export default Home;