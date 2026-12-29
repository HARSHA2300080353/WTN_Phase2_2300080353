import { useState, useEffect, useRef } from "react";

function EffectDemo() {
    const [count, setCount] = useState(0);
    const previousCount = useRef(0);

    useEffect(() => {
        console.log("HOOK: Component mounted");

        return () => {
            console.log("HOOK: Component cleanup executed");
        };
    }, []);

    useEffect(() => {
        if (previousCount.current !== count) {
            console.log("HOOK: Component updated. Count:", count);

            previousCount.current = count;
        }
    }, [count]);

    return (
        <div className="dom-box">
            <h3>Functional Component Using useEffect</h3>

            <p>Count: {count}</p>

            <button onClick={() => setCount(count + 1)}>
                Update Component
            </button>

            <p>Check the browser console for useEffect messages.</p>
        </div>
    );
}

export default EffectDemo;