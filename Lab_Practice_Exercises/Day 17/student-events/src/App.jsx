import { useState } from "react";
import EventDemo from "./components/EventDemo.jsx";
import RefDemo from "./components/RefDemo.jsx";
import LifecycleDemo from "./components/LifecycleDemo.jsx";
import EffectDemo from "./components/EffectDemo.jsx";
import "./App.css";

function App() {
    const [showClass, setShowClass] = useState(false);
    const [showEffect, setShowEffect] = useState(false);

    return (
        <main className="container">
            <h1>React Events, Refs and Lifecycle</h1>

            <EventDemo />

            <RefDemo />

            <section className="section">
                <h2>Class Component Lifecycle</h2>

                <button onClick={() => setShowClass(!showClass)}>
                    {showClass ? "Unmount Component" : "Mount Component"}
                </button>

                {showClass ? (
                    <LifecycleDemo />
                ) : (
                    <p>Class component is unmounted.</p>
                )}
            </section>

            <section className="section">
                <h2>Lifecycle Using useEffect</h2>

                <button onClick={() => setShowEffect(!showEffect)}>
                    {showEffect ? "Unmount Component" : "Mount Component"}
                </button>

                {showEffect ? (
                    <EffectDemo />
                ) : (
                    <p>Functional component is unmounted.</p>
                )}
            </section>
        </main>
    );
}

export default App;