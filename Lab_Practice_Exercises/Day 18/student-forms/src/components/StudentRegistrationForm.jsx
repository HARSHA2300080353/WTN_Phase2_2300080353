import { useState } from "react";
import StudentDetails from "./StudentDetails.jsx";

const initialValues = {
    studentName: "",
    rollNumber: "",
    email: "",
    department: "",
    gender: ""
};

function StudentRegistrationForm({ controlled }) {
    const [values, setValues] = useState(initialValues);
    const [errors, setErrors] = useState({});
    const [submittedStudent, setSubmittedStudent] = useState(null);

    function handleChange(event) {
        const { name, value } = event.target;

        setValues((previous) => ({
            ...previous,
            [name]: value
        }));
    }

    function fieldProps(name) {
        if (controlled) {
            return {
                name,
                value: values[name],
                onChange: handleChange
            };
        }

        return {
            name,
            defaultValue: ""
        };
    }

    function validate(data) {
        const newErrors = {};

        if (!data.studentName.trim()) {
            newErrors.studentName = "Student name is required";
        }

        if (!data.rollNumber.trim()) {
            newErrors.rollNumber = "Roll number is required";
        } else if (!/^STU[0-9]{4}$/.test(data.rollNumber)) {
            newErrors.rollNumber = "Enter roll number like STU1001";
        }

        if (!data.email.trim()) {
            newErrors.email = "Email is required";
        } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(data.email)) {
            newErrors.email = "Enter a valid email address";
        }

        if (!data.department) {
            newErrors.department = "Select a department";
        }

        if (!data.gender) {
            newErrors.gender = "Select a gender";
        }

        return newErrors;
    }

    function handleSubmit(event) {
        event.preventDefault();

        const data = controlled
            ? { ...values }
            : Object.fromEntries(new FormData(event.currentTarget));

        const validationErrors = validate(data);

        setErrors(validationErrors);

        if (Object.keys(validationErrors).length === 0) {
            setSubmittedStudent(data);
        } else {
            setSubmittedStudent(null);
        }
    }

    function handleReset() {
        setValues({ ...initialValues });
        setErrors({});
        setSubmittedStudent(null);
    }

    return (
        <section className="section">
            <h2>
                {controlled
                    ? "Controlled Student Registration Form"
                    : "Uncontrolled Student Registration Form"}
            </h2>

            <form
                onSubmit={handleSubmit}
                onReset={handleReset}
                noValidate
            >
                <label>
                    Student Name

                    <input
                        type="text"
                        placeholder="Enter student name"
                        {...fieldProps("studentName")}
                    />
                </label>

                {errors.studentName && (
                    <p className="error">{errors.studentName}</p>
                )}

                <label>
                    Roll Number

                    <input
                        type="text"
                        placeholder="STU1001"
                        {...fieldProps("rollNumber")}
                    />
                </label>

                {errors.rollNumber && (
                    <p className="error">{errors.rollNumber}</p>
                )}

                <label>
                    Email

                    <input
                        type="email"
                        placeholder="student@example.com"
                        {...fieldProps("email")}
                    />
                </label>

                {errors.email && (
                    <p className="error">{errors.email}</p>
                )}

                <label>
                    Department

                    <select {...fieldProps("department")}>
                        <option value="">Select Department</option>
                        <option value="CSE">CSE</option>
                        <option value="AI & DS">AI & DS</option>
                        <option value="ECE">ECE</option>
                        <option value="IT">IT</option>
                        <option value="Mechanical">Mechanical</option>
                    </select>
                </label>

                {errors.department && (
                    <p className="error">{errors.department}</p>
                )}

                <label>
                    Gender

                    <select {...fieldProps("gender")}>
                        <option value="">Select Gender</option>
                        <option value="Male">Male</option>
                        <option value="Female">Female</option>
                        <option value="Other">Other</option>
                    </select>
                </label>

                {errors.gender && (
                    <p className="error">{errors.gender}</p>
                )}

                {controlled && (
                    <p className="live-preview">
                        Live Student Name: {values.studentName}
                    </p>
                )}

                <div className="button-group">
                    <button type="submit">
                        Register Student
                    </button>

                    <button type="reset">
                        Reset
                    </button>
                </div>
            </form>

            {submittedStudent && (
                <StudentDetails student={submittedStudent} />
            )}
        </section>
    );
}

export default StudentRegistrationForm;