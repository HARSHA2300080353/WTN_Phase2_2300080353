function Comparison() {
    return (
        <section className="section">
            <h2>Component Pattern Comparison</h2>

            <div className="table-wrapper">
                <table>
                    <thead>
                    <tr>
                        <th>Feature</th>
                        <th>Normal Component</th>
                        <th>Higher Order Component</th>
                        <th>Render Props</th>
                    </tr>
                    </thead>

                    <tbody>
                    <tr>
                        <td>Definition</td>
                        <td>Regular React component</td>
                        <td>Function returning an enhanced component</td>
                        <td>Component receiving a render function</td>
                    </tr>

                    <tr>
                        <td>Purpose</td>
                        <td>Display UI</td>
                        <td>Reuse component behavior</td>
                        <td>Share logic with customizable UI</td>
                    </tr>

                    <tr>
                        <td>Example</td>
                        <td>StudentList</td>
                        <td>withLogger(StudentList)</td>
                        <td>CounterProvider</td>
                    </tr>

                    <tr>
                        <td>Code Reusability</td>
                        <td>Component reuse</td>
                        <td>Shared behavior through wrapping</td>
                        <td>Shared behavior through a function prop</td>
                    </tr>

                    <tr>
                        <td>Rendering</td>
                        <td>Component defines its UI</td>
                        <td>Wrapped component renders its UI</td>
                        <td>Caller controls the rendered UI</td>
                    </tr>
                    </tbody>
                </table>
            </div>
        </section>
    );
}

export default Comparison;