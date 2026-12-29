import {
    BrowserRouter,
    Routes,
    Route
} from "react-router-dom";

import Navbar from "./components/Navbar.jsx";
import ProtectedRoute from "./components/ProtectedRoute.jsx";

import Home from "./pages/Home.jsx";
import Student from "./pages/Student.jsx";
import Courses from "./pages/Courses.jsx";
import About from "./pages/About.jsx";
import Login from "./pages/Login.jsx";
import Dashboard from "./pages/Dashboard.jsx";

import StudentProvider from "./context/StudentContext.jsx";
import AuthProvider from "./context/AuthContext.jsx";

import "./App.css";

function App() {
    return (
        <StudentProvider>
            <AuthProvider>
                <BrowserRouter>
                    <Navbar />

                    <main className="container">
                        <Routes>
                            <Route path="/" element={<Home />} />

                            <Route path="/student" element={<Student />} />

                            <Route path="/courses" element={<Courses />} />

                            <Route path="/about" element={<About />} />

                            <Route path="/login" element={<Login />} />

                            <Route
                                path="/dashboard"
                                element={
                                    <ProtectedRoute>
                                        <Dashboard />
                                    </ProtectedRoute>
                                }
                            />
                        </Routes>
                    </main>
                </BrowserRouter>
            </AuthProvider>
        </StudentProvider>
    );
}

export default App;