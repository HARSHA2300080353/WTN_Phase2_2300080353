import { createContext, useState } from "react";

// eslint-disable-next-line react-refresh/only-export-components
export const AuthContext = createContext(null);

function AuthProvider({ children }) {
    const [user, setUser] = useState(null);

    function login(email, password) {
        if (
            email === "student@example.com" &&
            password === "Student@123"
        ) {
            setUser({
                name: "Rahul Sharma",
                email: email,
                studentId: "STU1001"
            });

            return true;
        }

        return false;
    }

    function logout() {
        setUser(null);
    }

    return (
        <AuthContext.Provider value={{ user, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
}

export default AuthProvider;