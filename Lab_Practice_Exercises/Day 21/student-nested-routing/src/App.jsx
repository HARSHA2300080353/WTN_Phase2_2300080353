import {
  BrowserRouter,
  Routes,
  Route
} from "react-router-dom";

import Navbar from "./components/Navbar.jsx";
import Home from "./pages/Home.jsx";
import StudentLayout from "./pages/StudentLayout.jsx";
import StudentList from "./pages/StudentList.jsx";
import StudentDetails from "./pages/StudentDetails.jsx";
import Courses from "./pages/Courses.jsx";
import About from "./pages/About.jsx";
import "./App.css";

function App() {
  return (
      <BrowserRouter>
        <Navbar />

        <main className="container">
          <Routes>
            <Route path="/" element={<Home />} />

            <Route path="/students" element={<StudentLayout />}>
              <Route index element={<StudentList />} />

              <Route
                  path=":studentId"
                  element={<StudentDetails />}
              />
            </Route>

            <Route path="/courses" element={<Courses />} />

            <Route path="/about" element={<About />} />

            <Route path="*" element={<h2>Page Not Found</h2>} />
          </Routes>
        </main>
      </BrowserRouter>
  );
}

export default App;