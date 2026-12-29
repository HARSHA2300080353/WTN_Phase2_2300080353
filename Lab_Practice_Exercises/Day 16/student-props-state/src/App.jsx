import StudentCard from "./components/StudentCard.jsx";
import Counter from "./components/Counter.jsx";
import MarksCalculator from "./components/MarksCalculator.jsx";
import StudentSearch from "./components/StudentSearch.jsx";
import "./App.css";

function App() {
    return (
        <main className="container">
            <h1>Student Management System</h1>

            <section className="section">
                <h2>Student Cards Using Props</h2>

                <div className="student-grid">
                    <StudentCard
                        studentId="STU1001"
                        studentName="Rahul Sharma"
                        department="CSE"
                        marks={85}
                    />

                    <StudentCard
                        studentId="STU1002"
                        studentName="Priya Reddy"
                        department="AI & DS"
                        marks={92}
                    />

                    <StudentCard
                        studentId="STU1003"
                        studentName="Arjun Kumar"
                        department="ECE"
                        marks={78}
                    />
                </div>
            </section>

            <Counter />
            <MarksCalculator />
            <StudentSearch />
        </main>
    );
}

export default App;