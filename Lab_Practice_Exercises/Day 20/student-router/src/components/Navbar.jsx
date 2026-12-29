import { useContext } from "react";
import { NavLink, useNavigate } from "react-router-dom";
import { AuthContext } from "../context/AuthContext.jsx";

function Navbar() {
    const { user, logout } = useContext(AuthContext);
    const navigate = useNavigate();

    function handleLogout() {
        logout();
        navigate("/login", { replace: true });
    }

    return (
        <nav className="navbar">
            <h2>Student Management</h2>

            <div className="nav-links">
                <NavLink to="/" end>Home</NavLink>
                <NavLink to="/student">Student</NavLink>
                <NavLink to="/courses">Courses</NavLink>
                <NavLink to="/about">About</NavLink>
                <NavLink to="/dashboard">Dashboard</NavLink>

                {user ? (
                    <button onClick={handleLogout}>Logout</button>
                ) : (
                    <NavLink to="/login">Login</NavLink>
                )}
            </div>
        </nav>
    );
}

export default Navbar;