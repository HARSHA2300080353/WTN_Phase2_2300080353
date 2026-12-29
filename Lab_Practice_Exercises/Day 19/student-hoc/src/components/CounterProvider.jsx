import { useState } from "react";

function CounterProvider({ render }) {
    const [count, setCount] = useState(0);

    function increment() {
        setCount((previous) => previous + 1);
    }

    function decrement() {
        setCount((previous) => previous - 1);
    }

    function reset() {
        setCount(0);
    }

    return render({
        count,
        increment,
        decrement,
        reset
    });
}

export default CounterProvider;