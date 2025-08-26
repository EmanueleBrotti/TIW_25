/**
 * Login page
 */
registerRoute("login", renderLogin, cleanupLogin)


function renderLogin() {
	let header = document.querySelector("header");

	header.style.backgroundColor = "white";
	header.innerHTML = "";

	document.querySelectorAll(".headerHr").forEach(el => {
		el.style.display = "none";
	});

	const app = document.getElementById("app");

	app.innerHTML = `
			<div id="loginBox">
				<h1>Welcome back!</h1>
				<br>

				<form id="loginForm">
					<input type="text" id="username" name="username" placeholder="Username" required> 
					<input type="password" id="password" name="password" placeholder="Password" required>
					<button type="submit">
						<b>Continue</b>
					</button>
				</form>

			<p class="error" id="loginError">
			</p>
			</div>`;

	document.getElementById("loginForm").addEventListener("submit", function(e) {
		e.preventDefault();

		makeCall("POST", "Login", this, function(req) {

			if (req.readyState === 4) {
				if (req.status === 200) {
					const msg = document.getElementById("loginError");
					msg.textContent = "";

					let user = JSON.parse(req.responseText);
					sessionStorage.setItem("user", JSON.stringify(user)); //save user to storage
					loginRedirect();
				} else {
					const msg = document.getElementById("loginError");
					msg.textContent = "Error: wrong username or password";
				}
			}
		});
	});
}

function cleanupLogin() {

	resetHeader();

	document.querySelectorAll(".headerHr").forEach(el => {
		el.style.display = "";
	});

}

//redirects to last page
function loginRedirect() {

	const page = readLastPage();

	if (page) {
		location.hash = page;
	} else {
		//if no cookie is found, go to buy page
		location.hash = "buy";
	}
}
