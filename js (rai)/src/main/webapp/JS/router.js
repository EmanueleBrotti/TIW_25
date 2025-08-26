
let currentPage = null;

function getHashParams() {
    let hash = window.location.hash.substring(1); // takes the url without #
    let params = {};
    
    if (hash.includes("?")) {
        let [page, queryString] = hash.split("?");
        params.page = page;

        queryString.split("&").forEach(pair => {
            let [key, value] = pair.split("=");
            params[key] = decodeURIComponent(value);
        });
    } else {
        params.page = hash;
    }

    return params;
}

function router() {
	let params = getHashParams();
	
	//finds the page name in the link (after #), if none is found routes to login
	const page = params.page || "login";
	
	if (currentPage && routes[currentPage] && routes[currentPage].cleanup) {
	        routes[currentPage].cleanup();
	    }
	
	if (routes[page]) {
	        routes[page].render(params);
			currentPage = page;
	} else {
	   		document.getElementById("app").innerHTML = "<h2>404 - Page not found</h2>";
	}
}

//when link changes, route to another page
window.addEventListener("hashchange", router);

//when the page is loaded for the first time, renders login
window.addEventListener("load", initPage);

function initPage () {
	router();
}

