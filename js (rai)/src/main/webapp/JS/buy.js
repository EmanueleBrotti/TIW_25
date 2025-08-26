/**
 * 
 */
registerRoute("buy", renderBuy, () => { });

function renderBuy() {
	resetHeader();
	setLastPage("");

	const app = document.getElementById("app");

	app.innerHTML = `
			<div id="searchBox">
				<form id="searchBar">
					<input type="text" id="keyword" name="keyword" placeholder="Search Auctions..." required>
					<button type="submit">Search</button>
				</form>
			</div>
			
			<div id="searchResults"></div>
			
			<div id="auctionHistory"></div>
			
			<div id="purchases"></div>
	`;

	makeCall("GET", "BuyPage", null, updatePurchases);

	//checks if auctions saved in cookies are still active. I could've check the expiration dates client-side if the app handled automatic expiration
	let auctionIds = getVisitedAuctionIds()
	if (auctionIds && auctionIds.length>0) {
		const url = "GetAuctions?" + auctionIds.map(id => "id=" + encodeURIComponent(id)).join("&");
		makeCall("GET", url, null, updateAuctionHistory);
	}

	document.getElementById("searchBar").addEventListener("submit", function(e) {
		e.preventDefault();

		makeCall("POST", "BuyPage", this, updateSearchResults);
	});

}

function updateSearchResults(req) {

	if (req.readyState === 4) {
		if (req.status === 200) {
			let data = JSON.parse(req.responseText);
			let searchResults = document.getElementById("searchResults");

			if (data.auctions && data.auctions.length > 0) {
				searchResults.innerHTML = "<h1>Results:</h1>";


				data.auctions.forEach(a => {
					let p = document.createElement("a");
					p.href = `#auctionDetails?auctionId=${a.id}`;
					p.className = "auctionLink";
					p.innerHTML = `
										<div class="auction">
											<span class="date">${formatTimeLeft(a.timeLeft)}</span>
										</div>`;
					let auctionContainer = p.querySelector("div.auction");
					//auction's offers
					if (a.offers && a.offers.length > 0) {
						let offer = document.createElement("span");
						offer.innerText = `Biggest offer: ${a.offers[0].price}$`;
						auctionContainer.appendChild(offer);
					} else {
						let noOffer = document.createElement("span");
						noOffer.innerText = `Starting price: ${a.startingPrice}$`;
						auctionContainer.appendChild(noOffer);
					}
					//auction's articles
					let articlesContainer = document.createElement("div");
					auctionContainer.appendChild(articlesContainer)
					articlesContainer.className = "articlesContainer";

					if (a.articles && a.articles.length > 0) {
						a.articles.forEach(ar => {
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

					searchResults.appendChild(p);
				});

				searchResults.appendChild(document.createElement("hr"));
			} else {
				searchResults.innerHTML = "";
			}
		} else if (req.status === 401) {
			location.hash = "#login";
			return;
		}
	}
}

function updateAuctionHistory(req) {
	if (req.readyState === 4) {
		if (req.status === 200) {
			let data = JSON.parse(req.responseText);
			
			const auctionHistory = document.getElementById("auctionHistory");
			if (Array.isArray(data)) {
				data = data.filter(a => a.active);
			}
			
			if (Array.isArray(data) && data.length > 0) {
				auctionHistory.innerHTML = "<h1>Auction History</h1>"
				data.forEach(a => {
					let p = document.createElement("a");
					p.href = `#auctionDetails?auctionId=${a.id}`;
					p.className = "auctionLink";
					p.innerHTML = `
			<div class="auction">
			<span class="date">${formatTimeLeft(a.timeLeft)}</span>
			</div>`;
					let auctionContainer = p.querySelector("div.auction");
					//auction's offers
					if (a.offers && a.offers.length > 0) {
						let offer = document.createElement("span");
						offer.innerText = `Biggest offer: ${a.offers[0].price}$`;
						auctionContainer.appendChild(offer);

					} else {
						let noOffer = document.createElement("span");
						noOffer.innerText = `Starting price: ${a.startingPrice}$`;
						auctionContainer.appendChild(noOffer);
					}
					//auction's articles
					let articlesContainer = document.createElement("div");
					auctionContainer.appendChild(articlesContainer)
					articlesContainer.className = "articlesContainer";

					if (a.articles && a.articles.length > 0) {
						a.articles.forEach(ar => {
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

					auctionHistory.appendChild(p);
				});
			} else {
				auctionHistory.innerHTML = "";
			}

		} else if (req.status === 401) {
			location.hash = "#login";
			return;
		}
	}
}

function updatePurchases(req) {
	if (req.readyState === 4) {
		if (req.status === 200) {
			let data = JSON.parse(req.responseText);
			let purchases = document.getElementById("purchases");

			if (data.purchases && data.purchases.length > 0) {
				purchases.innerHTML = "<h1>Purchase History:</h1>";

				data.purchases.forEach(p => {
					let a = document.createElement("a");
					a.href = `#auctionDetails?auctionId=${p.auction.id}`;
					a.className = "auctionLink";
					purchases.appendChild(a);

					let div = document.createElement("div");
					div.className = "auction";
					div.style.marginTop = "0.5em";
					a.appendChild(div);

					div.innerHTML = `
						<span>(${p.offer.date}) Price: ${p.offer.price}$</span>
					`;

					//auction's articles
					let articlesContainer = document.createElement("div");
					div.appendChild(articlesContainer)
					articlesContainer.className = "articlesContainer";

					if (p.auction.articles && p.auction.articles.length > 0) {
						p.auction.articles.forEach(ar => {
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
				});

			} else {
				purchases.innerHTML = "";
			}

		} else if (req.status === 401) {
			location.hash = "#login";
			return;
		}
	}
}