function About() {
    return (
        <section className="section route-content">
            <h1>About Student Management</h1>

            <p>
                This application demonstrates React Router concepts.
            </p>

            <ul>
                <li>Nested routing using Outlet</li>
                <li>Dynamic routing using useParams</li>
                <li>Navigation using NavLink</li>
                <li>Programmatic navigation using useNavigate</li>
                <li>Page transitions using CSS</li>
            </ul>
        </section>
    );
}

export default About;