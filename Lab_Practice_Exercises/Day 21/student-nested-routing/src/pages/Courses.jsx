function Courses() {
    const courses = [
        { id: "CRS101", name: "Java Programming" },
        { id: "CRS102", name: "React JS" },
        { id: "CRS103", name: "Database Management" }
    ];

    return (
        <section className="section route-content">
            <h1>Available Courses</h1>

            <div className="card-grid">
                {courses.map((course) => (
                    <div className="info-card" key={course.id}>
                        <h3>{course.name}</h3>
                        <p>Course ID: {course.id}</p>
                    </div>
                ))}
            </div>
        </section>
    );
}

export default Courses;