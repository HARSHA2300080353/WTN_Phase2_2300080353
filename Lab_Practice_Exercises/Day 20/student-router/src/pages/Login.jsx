import { useState, useContext } from "react";
import { Navigate, useNavigate, useLocation } from "react-router-dom";
import { AuthContext } from "../context/AuthContext.jsx";

function Login() {
    const { user, login } = useContext(AuthContext);

    const navigate = useNavigate();
    const location = useLocation();

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");

    function handleSubmit(event) {
        event.preventDefault();

        if (login(email, password)) {
            setError("");
            navigate("/dashboard", { replace: true });
        } else {
            setError("Invalid email or password");
        }
    }

    if (user) {
        return <Navigate to="/dashboard" replace />;
    }

    return (
        <section className="section login-form">
            <h1>Student Login</h1>

            {location.state?.protected && (
                <p className="notice">
                    Please log in to access the Student Dashboard.
                </p>
            )}

            <form onSubmit={handleSubmit}>
                <label>Email</label>

                <input
                    type="email"
                    value={email}
                    placeholder="Enter email"
                    onChange={(e) => setEmail(e.target.value)}
                    required
                />

                <label>Password</label>

                <input
                    type="password"
                    value={password}
                    placeholder="Enter password"
                    onChange={(e) => setPassword(e.target.value)}
                    required
                />

                {error && <p className="error">{error}</p>}

                <button type="submit">Login</button>
            </form>
        </section>
    );
}

export default Login;