/**
 * Home page
 */
registerRoute("home", renderHome, cleanupHome);

function renderHome() {
	setLastPage("");
	const header = document.querySelector("header");
		header.style.display = "none";
	const logo = document.getElementById("logo");
		logo.style.display = "none";
		
		document.querySelectorAll(".headerHr").forEach(el => {
			  el.style.display = "none";
			});
		
	const app = document.getElementById("app");
		
		app.innerHTML = `
		<div id="homeBox">
				<a href="#buy">
					<div class="homeContainer">
						<h1 class="homeLabel">BUY</h1>

						<img src="IMG/buy.jpg" class="homeImg">
					</div>
				</a> <a href="#sell">
					<div class="homeContainer">
						<h1 class="homeLabel">SELL</h1>
						<img src="IMG/sell.jpg" class="homeImg">
					</div>
				</a>
			</div>`
}

function cleanupHome() {
	const header = document.querySelector("header");
			header.style.display = "";
		const logo = document.getElementById("logo");
			logo.style.display = "";
	
			document.querySelectorAll(".headerHr").forEach(el => {
				  el.style.display = "";
				});
}