import { useState } from "react";

function Counter() {
    const [count, setCount] = useState(0);

    return (
        <section className="section counter">
            <h2>Counter Application Using useState</h2>

            <p className="counter-value">{count}</p>

            <div className="button-group">
                <button onClick={() => setCount(count + 1)}>
                    Increment
                </button>

                <button onClick={() => setCount(count - 1)}>
                    Decrement
                </button>

                <button onClick={() => setCount(0)}>
                    Reset
                </button>
            </div>
        </section>
    );
}

export default Counter;