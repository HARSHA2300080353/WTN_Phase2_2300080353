import { createContext } from "react";

// eslint-disable-next-line react-refresh/only-export-components
export const StudentContext = createContext(null);

function StudentProvider({ children }) {
    const students = [
        {
            id: "STU1001",
            name: "Rahul Sharma",
            department: "CSE"
        },
        {
            id: "STU1002",
            name: "Priya Reddy",
            department: "AI & DS"
        },
        {
            id: "STU1003",
            name: "Arjun Kumar",
            department: "ECE"
        }
    ];

    const courses = [
        {
            id: "CRS101",
            name: "Java Programming",
            duration: "8 Weeks"
        },
        {
            id: "CRS102",
            name: "React JS",
            duration: "6 Weeks"
        },
        {
            id: "CRS103",
            name: "Database Management",
            duration: "5 Weeks"
        }
    ];

    return (
        <StudentContext.Provider value={{ students, courses }}>
            {children}
        </StudentContext.Provider>
    );
}

export default StudentProvider;