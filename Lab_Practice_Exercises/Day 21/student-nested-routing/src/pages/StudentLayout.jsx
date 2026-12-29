import { NavLink, Outlet } from "react-router-dom";

function StudentLayout() {
    return (
        <section className="section">
            <h1>Student Management</h1>

            <nav className="student-nav">
                <NavLink to="/students" end>
                    All Students
                </NavLink>
            </nav>

            <Outlet />
        </section>
    );
}

export default StudentLayout;