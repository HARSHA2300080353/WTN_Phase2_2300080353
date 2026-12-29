import { useState } from "react";

function MarksCalculator() {
    const [java, setJava] = useState("");
    const [react, setReact] = useState("");
    const [sql, setSql] = useState("");
    const [result, setResult] = useState(null);

    function calculateMarks(event) {
        event.preventDefault();

        const mark1 = Number(java);
        const mark2 = Number(react);
        const mark3 = Number(sql);

        const total = mark1 + mark2 + mark3;
        const average = total / 3;

        const status =
            mark1 >= 35 && mark2 >= 35 && mark3 >= 35
                ? "Pass"
                : "Fail";

        setResult({ total, average, status });
    }

    function resetMarks() {
        setJava("");
        setReact("");
        setSql("");
        setResult(null);
    }

    return (
        <section className="section">
            <h2>Student Marks Calculator</h2>

            <form onSubmit={calculateMarks}>
                <label>Java Marks</label>
                <input
                    type="number"
                    min="0"
                    max="100"
                    value={java}
                    onChange={(e) => {
                        setJava(e.target.value);
                        setResult(null);
                    }}
                    placeholder="Enter Java marks"
                    required
                />

                <label>React Marks</label>
                <input
                    type="number"
                    min="0"
                    max="100"
                    value={react}
                    onChange={(e) => {
                        setReact(e.target.value);
                        setResult(null);
                    }}
                    placeholder="Enter React marks"
                    required
                />

                <label>SQL Marks</label>
                <input
                    type="number"
                    min="0"
                    max="100"
                    value={sql}
                    onChange={(e) => {
                        setSql(e.target.value);
                        setResult(null);
                    }}
                    placeholder="Enter SQL marks"
                    required
                />

                <div className="button-group">
                    <button type="submit">Calculate</button>

                    <button type="button" onClick={resetMarks}>
                        Reset
                    </button>
                </div>
            </form>

            {result && (
                <div className="result-box">
                    <h3>Result</h3>

                    <p>Total Marks: {result.total} / 300</p>
                    <p>Average: {result.average.toFixed(2)}%</p>

                    <p className={result.status === "Pass" ? "pass" : "fail"}>
                        Result: {result.status}
                    </p>
                </div>
            )}
        </section>
    );
}

export default MarksCalculator;