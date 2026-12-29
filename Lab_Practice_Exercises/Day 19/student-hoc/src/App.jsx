import { useState } from "react";
import StudentList from "./components/StudentList.jsx";
import CourseList from "./components/CourseList.jsx";
import CounterProvider from "./components/CounterProvider.jsx";
import Comparison from "./components/Comparison.jsx";
import withLogger from "./hoc/withLogger.js";
import "./App.css";

const StudentListWithLogger = withLogger(StudentList);
const CourseListWithLogger = withLogger(CourseList);

function App() {
  const [showLists, setShowLists] = useState(true);

  return (
      <main className="container">
        <h1>Higher Order Components and Render Props</h1>

        <section className="section">
          <h2>Normal Component</h2>

          <StudentList />
        </section>

        <section className="section">
          <h2>Higher Order Components - withLogger</h2>

          <button onClick={() => setShowLists(!showLists)}>
            {showLists ? "Unmount Components" : "Mount Components"}
          </button>

          {showLists && (
              <div className="list-grid">
                <StudentListWithLogger />
                <CourseListWithLogger />
              </div>
          )}

          <p>Check the browser console for HOC lifecycle logs.</p>
        </section>

        <section className="section">
          <h2>Render Props Example</h2>

          <CounterProvider
              render={({ count, increment, decrement, reset }) => (
                  <div className="counter">
                    <p className="counter-value">{count}</p>

                    <div className="button-group">
                      <button onClick={increment}>Increment</button>
                      <button onClick={decrement}>Decrement</button>
                      <button onClick={reset}>Reset</button>
                    </div>
                  </div>
              )}
          />
        </section>

        <Comparison />
      </main>
  );
}

export default App;