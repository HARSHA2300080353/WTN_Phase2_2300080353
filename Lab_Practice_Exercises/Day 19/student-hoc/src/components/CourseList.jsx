function CourseList() {
    const courses = [
        { id: "CRS101", name: "Java Programming" },
        { id: "CRS102", name: "React JS" },
        { id: "CRS103", name: "Database Management" }
    ];

    return (
        <div className="list-card">
            <h3>Course List</h3>

            {courses.map((course) => (
                <div className="record" key={course.id}>
                    <strong>{course.name}</strong>
                    <p>Course ID: {course.id}</p>
                </div>
            ))}
        </div>
    );
}

export default CourseList;