import { useRef, useState } from "react";

function RefDemo() {
    const inputRef = useRef(null);
    const elementRef = useRef(null);

    const [inputValue, setInputValue] = useState("");

    function focusInput() {
        inputRef.current.focus();
    }

    function readInput() {
        setInputValue(inputRef.current.value);
    }

    function highlightElement() {
        elementRef.current.style.backgroundColor = "#dbeafe";
        elementRef.current.style.color = "#1e40af";
        elementRef.current.style.border = "2px solid #2563eb";
    }

    return (
        <section className="section">
            <h2>React useRef Demonstration</h2>

            <label>Student Name</label>

            <input
                type="text"
                ref={inputRef}
                placeholder="Enter student name"
            />

            <div className="button-group">
                <button onClick={focusInput}>
                    Focus Input
                </button>

                <button onClick={readInput}>
                    Read Input Value
                </button>

                <button onClick={highlightElement}>
                    Highlight DOM Element
                </button>
            </div>

            <p>Input Value: {inputValue}</p>

            <div ref={elementRef} className="dom-box">
                This DOM element is accessed using useRef.
            </div>
        </section>
    );
}

export default RefDemo;