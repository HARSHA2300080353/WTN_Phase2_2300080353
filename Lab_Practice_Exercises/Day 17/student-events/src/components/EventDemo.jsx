import { useState } from "react";

function EventDemo() {
    const [name, setName] = useState("");
    const [message, setMessage] = useState("");
    const [clicks, setClicks] = useState(0);

    function handleClick() {
        setClicks(clicks + 1);
    }

    function handleChange(event) {
        setName(event.target.value);
    }

    function handleSubmit(event) {
        event.preventDefault();
        setMessage(`Student ${name} registered successfully!`);
    }

    return (
        <section className="section">
            <h2>React Event Handling</h2>

            <h3>onClick Event</h3>

            <button onClick={handleClick}>
                Click Me
            </button>

            <p>Button clicked: {clicks} times</p>

            <h3>onChange and onSubmit Events</h3>

            <form onSubmit={handleSubmit}>
                <label>Student Name</label>

                <input
                    type="text"
                    placeholder="Enter student name"
                    value={name}
                    onChange={handleChange}
                    required
                />

                <p>Live Input: {name}</p>

                <button type="submit">
                    Register Student
                </button>
            </form>

            {message && (
                <p className="success">{message}</p>
            )}
        </section>
    );
}

export default EventDemo;