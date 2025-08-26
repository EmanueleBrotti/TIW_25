/**
 * 
 */
registerRoute("logout", logout, () => { })

function logout() {
	
	makeCall("GET", "Logout", null, function(req) {
		
		if (req.readyState === 4 && req.status === 200) {
			sessionStorage.removeItem("user");
			location.hash = "#login"; 
		}
	});
}