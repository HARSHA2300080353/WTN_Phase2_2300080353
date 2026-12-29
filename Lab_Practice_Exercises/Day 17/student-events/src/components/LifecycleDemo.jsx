import { Component } from "react";

class LifecycleDemo extends Component {
    constructor(props) {
        super(props);

        this.state = {
            count: 0
        };
    }

    componentDidMount() {
        console.log("CLASS: componentDidMount() executed");
    }

    componentDidUpdate(prevProps, prevState) {
        if (prevState.count !== this.state.count) {
            console.log(
                "CLASS: componentDidUpdate() executed. Count:",
                this.state.count
            );
        }
    }

    componentWillUnmount() {
        console.log("CLASS: componentWillUnmount() executed");
    }

    render() {
        return (
            <div className="dom-box">
                <h3>Class Component Lifecycle</h3>

                <p>Count: {this.state.count}</p>

                <button
                    onClick={() =>
                        this.setState((previous) => ({
                            count: previous.count + 1
                        }))
                    }
                >
                    Update Component
                </button>

                <p>Check the browser console for lifecycle messages.</p>
            </div>
        );
    }
}

export default LifecycleDemo;