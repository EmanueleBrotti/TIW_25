/**
 * 
 */
function setLastPage(page) {
	const userJson = sessionStorage.getItem("user");
	let userId = "";
	if (userJson) {
		const user = JSON.parse(userJson);
		userId = user.id;
	} else { return; }

	const cookieName = "lastPage_" + userId;

	let expiryDate = new Date();
	const month = (expiryDate.getMonth() + 1); //moves to next month
	expiryDate.setMonth(month);

	document.cookie = cookieName + "=" + encodeURIComponent(page) + ";expires=" + expiryDate.toUTCString() + ";path=/";

}

function readLastPage() {
	const userJson = sessionStorage.getItem("user");
	let userId = "";
	if (userJson) {
		const user = JSON.parse(userJson);
		userId = user.id;
	} else { return null; }

	const cookieName = "lastPage_" + userId + "=";

	const cookies = document.cookie.split(";").map(c => c.trim());
	for (let c of cookies) {
		if (c.startsWith(cookieName)) {
			const page = decodeURIComponent(c.substring(cookieName.length));
			if (page && page.length > 0) {
				return page;
			}
		}
	}

	return null;
}

function saveVisitedAuctionIds(auctionIds) {
	const userJson = sessionStorage.getItem("user");
		let userId = "";
		if (userJson) {
			const user = JSON.parse(userJson);
			userId = user.id;
		} else { return; }

	const cookieName = "visitedAuctions_" + userId;
	
	let expiryDate = new Date();
	const month = (expiryDate.getMonth() + 1);
	expiryDate.setMonth(month);
		
    document.cookie = cookieName + "=" + encodeURIComponent(JSON.stringify(auctionIds)) + ";expires=" + expiryDate.toUTCString() + ";path=/";
}


function getVisitedAuctionIds() {
	const userJson = sessionStorage.getItem("user");
	let userId = "";
	if (userJson) {
		const user = JSON.parse(userJson);
		userId = user.id;
	} else { return null; }

	const cookieName = "visitedAuctions_" + userId + "=";
	const cookies = document.cookie.split(";").map(c => c.trim());
	for (let c of cookies) {
		if (c.startsWith(cookieName)) {
			return JSON.parse(decodeURIComponent(c.substring(cookieName.length)));
		}
	}
	return [];
}

function storeInAuctionHistory(auctionId) {
	if (!auctionId) {return;}
	
	let auctionIds = getVisitedAuctionIds();
	if (!auctionIds.includes(auctionId)) {
	    auctionIds.push(auctionId);
		//max of 10, arbitrary limitation:
		if (auctionIds.length > 10) {
		    auctionIds.shift();
		  }
	    saveVisitedAuctionIds(auctionIds);
	}
}