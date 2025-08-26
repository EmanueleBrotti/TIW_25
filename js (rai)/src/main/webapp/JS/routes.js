//links names to page rendering methods
const routes = {};

function registerRoute(name, renderFunction, cleanupFunction) {
    routes[name] = {
        render: renderFunction,
        cleanup: cleanupFunction,
    };
}

