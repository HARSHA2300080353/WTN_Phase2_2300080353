import { useEffect, useState } from "react";

import {
  getStudents,
  addStudent,
  updateStudent,
  deleteStudent,
} from "./api/studentApi";

import "./App.css";

const emptyForm = {
  studentName: "",
  department: "",
  email: "",
  marks: "",
};

function App() {
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState({ ...emptyForm });
  const [search, setSearch] = useState("");
  const [editingId, setEditingId] = useState(null);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [connected, setConnected] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");

  async function loadStudents() {
    setLoading(true);
    setError("");

    try {
      const data = await getStudents();

      setStudents(data);
      setConnected(true);
    } catch (err) {
      setConnected(false);
      setError("Unable to load students. " + err.message);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadStudents();
  }, []);

  function handleChange(event) {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  function resetForm() {
    setForm({ ...emptyForm });
    setEditingId(null);
  }

  async function handleSubmit(event) {
    event.preventDefault();

    setError("");
    setSuccess("");
    setSaving(true);

    const student = {
      studentName: form.studentName.trim(),
      department: form.department.trim(),
      email: form.email.trim(),
      marks: Number(form.marks),
    };

    try {
      if (editingId === null) {
        await addStudent(student);

        setSuccess("Student registered successfully!");
      } else {
        await updateStudent(editingId, student);

        setSuccess("Student updated successfully!");
      }

      resetForm();

      await loadStudents();

    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  function handleEdit(student) {
    setEditingId(student.studentId);

    setForm({
      studentName: student.studentName,
      department: student.department,
      email: student.email,
      marks: String(student.marks),
    });

    setSuccess("");
    setError("");

    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function handleDelete(id) {
    const confirmed = window.confirm(
        "Are you sure you want to delete this student?"
    );

    if (!confirmed) return;

    setSaving(true);
    setError("");
    setSuccess("");

    try {
      await deleteStudent(id);

      if (editingId === id) {
        resetForm();
      }

      setSuccess("Student deleted successfully!");

      await loadStudents();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  const query = search.trim().toLowerCase();

  const filteredStudents = students.filter((student) =>
      [
        student.studentId,
        student.studentName,
        student.department,
        student.email,
      ].some((value) =>
          String(value).toLowerCase().includes(query)
      )
  );

  const passedStudents = students.filter(
      (student) => student.marks >= 40
  ).length;

  return (
      <main className="container">

        <header className="header">
          <h1>Student Management System</h1>
          <p>React and Spring Boot REST API Integration</p>

          <span className={connected ? "online" : "offline"}>
          {connected
              ? "Backend Connected"
              : "Backend Not Connected"}
        </span>
        </header>

        <section className="stats">

          <div className="stat-card">
            <h3>Total Students</h3>
            <strong>{students.length}</strong>
          </div>

          <div className="stat-card">
            <h3>Passed Students</h3>
            <strong>{passedStudents}</strong>
          </div>

          <div className="stat-card">
            <h3>Failed Students</h3>
            <strong>{students.length - passedStudents}</strong>
          </div>

        </section>

        {success && (
            <div className="success">{success}</div>
        )}

        {error && (
            <div className="error" role="alert">{error}</div>
        )}

        <section className="panel">

          <h2>
            {editingId === null
                ? "Student Registration"
                : "Update Student"}
          </h2>

          <form onSubmit={handleSubmit}>

            <div className="form-grid">

              <label>
                Student Name
                <input
                    type="text"
                    name="studentName"
                    value={form.studentName}
                    onChange={handleChange}
                    placeholder="Enter student name"
                    required
                />
              </label>

              <label>
                Department
                <select
                    name="department"
                    value={form.department}
                    onChange={handleChange}
                    required
                >
                  <option value="">Select department</option>
                  <option value="CSE">CSE</option>
                  <option value="AI & DS">AI & DS</option>
                  <option value="ECE">ECE</option>
                  <option value="EEE">EEE</option>
                  <option value="IT">IT</option>
                </select>
              </label>

              <label>
                Email
                <input
                    type="email"
                    name="email"
                    value={form.email}
                    onChange={handleChange}
                    placeholder="student@example.com"
                    required
                />
              </label>

              <label>
                Marks
                <input
                    type="number"
                    name="marks"
                    min="0"
                    max="100"
                    value={form.marks}
                    onChange={handleChange}
                    placeholder="Enter marks"
                    required
                />
              </label>

            </div>

            <div className="actions">

              <button
                  type="submit"
                  disabled={saving || loading || !connected}
              >
                {saving
                    ? "Please wait..."
                    : editingId === null
                        ? "Register Student"
                        : "Update Student"}
              </button>

              <button
                  type="button"
                  className="secondary"
                  onClick={resetForm}
                  disabled={saving}
              >
                Clear
              </button>

            </div>

          </form>

        </section>

        <section className="panel">

          <div className="list-header">

            <h2>Student List</h2>

            <button
                onClick={loadStudents}
                disabled={loading || saving}
            >
              Refresh
            </button>

          </div>

          <input
              className="search"
              type="text"
              placeholder="Search by ID, name, department or email..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
          />

          {loading ? (

              <p className="loading">Loading students...</p>

          ) : filteredStudents.length === 0 ? (

              <p>No students found.</p>

          ) : (

              <div className="table-wrapper">

                <table>

                  <thead>
                  <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Department</th>
                    <th>Email</th>
                    <th>Marks</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                  </thead>

                  <tbody>

                  {filteredStudents.map((student) => (

                      <tr key={student.studentId}>

                        <td>{student.studentId}</td>
                        <td>{student.studentName}</td>
                        <td>{student.department}</td>
                        <td>{student.email}</td>
                        <td>{student.marks}</td>

                        <td>
                      <span
                          className={
                            student.marks >= 40 ? "pass" : "fail"
                          }
                      >
                        {student.marks >= 40 ? "Pass" : "Fail"}
                      </span>
                        </td>

                        <td className="row-actions">

                          <button
                              className="edit"
                              disabled={saving || !connected}
                              onClick={() => handleEdit(student)}
                          >
                            Edit
                          </button>

                          <button
                              className="delete"
                              disabled={saving || !connected}
                              onClick={() =>
                                  handleDelete(student.studentId)
                              }
                          >
                            Delete
                          </button>

                        </td>

                      </tr>

                  ))}

                  </tbody>

                </table>

              </div>

          )}

          <p className="count">
            Showing {filteredStudents.length} of {students.length}
            {" "}students
          </p>

        </section>

        <footer>
          WTN Day 22 — Full Stack Student Management
        </footer>

      </main>
  );
}

export default App;