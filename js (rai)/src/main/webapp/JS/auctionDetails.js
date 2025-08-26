/**
 * 
 */

registerRoute("auctionDetails", renderAuctionDetails, () => { })

function renderAuctionDetails(params) {

	resetHeader();

	const app = document.getElementById("app");

	app.innerHTML = `
		<h1 style="margin-bottom: 0;">Auction Details:</h1>
					
		<ul id="auctionDetails">
		</ul>
					
		<div id="closeAuctionBox">
			<form id="closeAuctionForm"></form>
		</div>
					
		<h1 style="margin: 0;">Articles:</h1>
		<div class="articlesContainer" style="width:98%"></div>
					
		<h1 style="margin-bottom: 0;">Offers:</h1>
		<div id="offersContainer"></div>
					
		<div id="offerBox">
		<hr id="addOfferHr" style="display: none;">
		<form id="addOfferForm"></form>
		</div>
	
	
	`;

	if (params.auctionId) {
		makeCall("GET", `AuctionDetails?auctionId=${params.auctionId}`, null, updateAuctionDetails);
	} else {
		app.innerHTML = "<h2>404 - Auction not found</h2>";
		return;
	}

	document.getElementById("closeAuctionForm").addEventListener("submit", function(e) {
		e.preventDefault();

		makeCall("POST", "CloseAuction", this, function(req) {

			if (req.readyState === 4) {
				if (req.status === 200) {

					makeCall("GET", `AuctionDetails?auctionId=${params.auctionId}`, null, updateAuctionDetails);

				} else if (req.status === 401) {
					location.hash = "#login";
					return;
				}
			}
		});
	});

	document.getElementById("addOfferForm").addEventListener("submit", function(e) {
		e.preventDefault();

		makeCall("POST", "CreateOffer", this, function(req) {

			if (req.readyState === 4) {
				if (req.status === 200) {

					makeCall("GET", `AuctionDetails?auctionId=${params.auctionId}`, null, updateAuctionDetails);


				} else if (req.status === 401) {
					location.hash = "#login";
					return;
				}
			}
		});
	});
}

//i split updateAuctionDetails just in case i wanted to refresh some individual pieces, but in reality the auction can expire / be closed while a new offer is added,
//or a last minute offer can be added before an auction closes, so at the end i refreshed most of the details
function updateAuctionDetails(req) {
	if (req.readyState === 4) {
		if (req.status === 200) {
			let data = JSON.parse(req.responseText);
			//if user doesn't own the auction and it's active saves it to auction history
			if (data.auction && data.auction.active && !(data.isAuctionOwner)) {
				storeInAuctionHistory(data.auction.id);
			}

			updateAuctionInformations(req);

			//auction articles
			let articlesContainer = document.querySelector(".articlesContainer");
			articlesContainer.innerHTML = "";

			if (data.auction.articles && data.auction.articles.length > 0) {
				data.auction.articles.forEach(ar => {
					let articleBox = document.createElement("div");
					articleBox.className = "articleBox";
					articleBox.innerHTML = `
						<span>${ar.name} (${ar.id})</span>
						<img class="articleImg" alt="article" src="Image?path=${encodeURIComponent(ar.imgUrl.replace(/\\/g, "/").trim())}"></img>
						<span>${ar.description}</span>
										`;
					articlesContainer.appendChild(articleBox);
				});
			}

			updateAuctionOffers(req);

		} else if (req.status === 401) {
			location.hash = "#login";
			return;
		} else {
			app.innerHTML = `<h2>Encountered an error while fetching auction (${req.status})</h2>`;
		}
	}
}

//updates informations like auction's owner, remaining time...
function updateAuctionInformations(req) {
	if (req.readyState === 4) {
		if (req.status === 200) {
			let data = JSON.parse(req.responseText);

			const auctionDetails = document.getElementById("auctionDetails");
			auctionDetails.innerHTML = "";
			let auctionOwnerDetails = document.createElement("li");
			auctionDetails.appendChild(auctionOwnerDetails);
			auctionOwnerDetails.innerText = `Auction's owner: ${data.auctionOwner.username}`;

			let li = document.createElement("li");
			li.id = "auctionDate";
			auctionDetails.appendChild(li);

			if (data.auction.active) {
				li.innerText = formatTimeLeft(data.auction.timeLeft);

				if (data.isAuctionOwner) {
					if (data.auction.timeLeft < 0) {

						let closeAuctionForm = document.getElementById("closeAuctionForm");

						closeAuctionForm.innerHTML = `
										<input type="hidden" name="auctionId" value="${data.auction.id}" />
										<button type="submit">Close Auction</button>
									`;
					}
				} else {

					document.getElementById("addOfferHr").style.display = "";
					let addOfferForm = document.getElementById("addOfferForm");
					let offerText = "Add an offer ";

					if (data.auction.offers && data.auction.offers.length > 0) {
						offerText += `(Minimum increment :${data.auction.minimumIncrement}$)`;
					}

					addOfferForm.innerHTML = `
										<input type="hidden" name="auctionId" value="${data.auction.id}" />
										<label for="price"><b>${offerText}</b></label>
										<input type="number" min="1" step="1" id="price" name="price" required />
										<button type="submit">Bid</button>
									`;

				}
			} else {
				let closedText = "Closed.";

				if (data.buyer) {
					closedText += ` Buyer: ${data.buyer.username} (${data.buyer.name} ${data.buyer.surname}, ${data.buyer.address}) for ${data.auction.offers[0].price}$`;
				}

				li.innerText = closedText;
			}


		} else if (req.status === 401) {
			location.hash = "#login";
			return;
		}
	}
}

//updates the offers list
function updateAuctionOffers(req) {
	if (req.readyState === 4) {
		if (req.status === 200) {
			let data = JSON.parse(req.responseText);

			//auction offers
			let offersContainer = document.getElementById("offersContainer");
			offersContainer.innerHTML = "";

			if (data.auction.offers && data.auction.offers.length > 0) {

				let offertList = document.createElement("ul");
				offersContainer.appendChild(offertList);
				data.auction.offers.forEach(o => {
					let offerEntry = document.createElement("li");
					offertList.appendChild(offerEntry);
					offerEntry.innerText = `${o.buyer.username}: ${o.price}$ (${o.date})`;
				});
			} else {
				offersContainer.innerHTML = `<p>No offers found. Starting price is ${data.auction.startingPrice}$.</p>`
			}


		} else if (req.status === 401) {
			location.hash = "#login";
			return;
		}
	}
}