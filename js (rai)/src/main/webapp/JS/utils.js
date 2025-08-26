/**
 * AJAX call management
 */

function makeCall(method, url, formElement, cback, reset = true) {
	let req = new XMLHttpRequest(); // visible by closure

	req.onreadystatechange = function() {
		cback(req); //when state changes call cback
	};
	req.open(method, url);
	if (formElement === null) {
		req.send();
	} else { //if a form is linked then it sends its data
		req.send(new FormData(formElement));
	}
	if (formElement !== null && reset === true) {
		formElement.reset();
	}
}

function resetHeader() {
	let header = document.querySelector("header");

	header.style.display = "";
	header.style.backgroundColor = "";

	const userJson = sessionStorage.getItem("user");
	let username = "Guest";

	if (userJson) {
		const user = JSON.parse(userJson);
		username = user.username;
	}
	let message = `Hello ${username}!`;
	header.innerHTML = `<b>${message}</b> <a href="#logout">(Logout)</a>`;
}

function formatTimeLeft(timeLeftMillis) {
	if (timeLeftMillis <= 0) {
		return "(expired)";
	}

	let totalMinutes = Math.floor(timeLeftMillis / 60000);
	let days = Math.floor(totalMinutes / (24 * 60));
	let hours = Math.floor((totalMinutes % (24 * 60)) / 60);
	let minutes = totalMinutes % 60;

	return `${days} Days, ${hours} Hours, ${minutes} Minutes left.`;
}