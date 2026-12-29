import { createElement, useEffect } from "react";

function withLogger(WrappedComponent) {
    const componentName =
        WrappedComponent.displayName || WrappedComponent.name;

    function LoggedComponent(props) {
        useEffect(() => {
            console.log(`${componentName} component mounted`);

            return () => {
                console.log(`${componentName} component unmounted`);
            };
        }, []);

        return createElement(WrappedComponent, props);
    }

    LoggedComponent.displayName = `withLogger(${componentName})`;

    return LoggedComponent;
}

export default withLogger;