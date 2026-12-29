import StudentRegistrationForm from "./components/StudentRegistrationForm.jsx";
import "./App.css";

function App() {
  return (
      <main className="container">
        <h1>Student Registration System</h1>

        <StudentRegistrationForm controlled={true} />

        <StudentRegistrationForm controlled={false} />
      </main>
  );
}

export default App;