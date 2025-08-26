/**
 * Buy page
 */

registerRoute("sell", renderSell, () => { })

function renderSell() {
	resetHeader();

	const app = document.getElementById("app");

	app.innerHTML = `
		<div id="auctionBox">
			<h1>Active Auctions:</h1>

			<div id="activeAuctionsList"><p>No Auctions found.</p></div>

			<h1>Closed Auctions:</h1>

			<div id="closedAuctionsList"><p>No Auctions found.</p></div>

			<hr>

			<h3>Add article:</h3>

			<form id="articleForm">
				<input type="text" id="name" name="name" required
					placeholder="Article Name" maxlength="45" />

				<textarea id="description" name="description" required maxlength="200"
					style="resize: vertical;" placeholder="Article Description"></textarea>

				<input type="number" id="price" min="1" step="1" name="price" required
					placeholder="Price" /> <span> <label for="image">Image:</label>
					<input type="file" id="image" name="image" accept="image/*" required />
				</span>

				<button type="submit">Upload</button>
			</form>
			<p class="error" id="articleError"></p>
			<hr>

			<h3>Add auction:</h3>

			<div id="avaibleArticlesList"> 
			<form id="auctionForm">
			
			</form>
			<span class="error" id="auctionError"></span>
			<span id="noArticlesText" style="margin-bottom: 1em;">Upload an article first.</span> 
			
			</div>
			
			
		</div>
		`;


	makeCall("GET", "SellPage", null, updateSellPageLists);

	document.getElementById("articleForm").addEventListener("submit", function(e) {
		e.preventDefault();

		makeCall("POST", "CreateArticle", this, function(req) {

			if (req.readyState === 4) {
				if (req.status === 200) {
					const msg = document.getElementById("articleError");
					msg.textContent = "";

					setLastPage("");
					makeCall("GET", "SellPage", null, updateAvaibleArticles);

				} else if (req.status === 401) {
					location.hash = "#login";
					return;
				} else {
					const msg = document.getElementById("articleError");
					msg.textContent = "Error uploading an article (" + req.status + ")";
				}
			}
		});
	});

	document.getElementById("auctionForm").addEventListener("submit", function(e) {
		e.preventDefault();

		makeCall("POST", "CreateAuction", this, function(req) {

			if (req.readyState === 4) {
				if (req.status === 200) {
					const msg = document.getElementById("auctionError");
					msg.textContent = "";

					setLastPage("sell");

					makeCall("GET", "SellPage", null, function(req) {
						if (req.readyState === 4) {
							if (req.status === 200) {
								updateActiveAuctions(req);
								updateAvaibleArticles(req);
							} else if (req.status === 401) {
								location.hash = "#login";
								return;
							}
						}
					});

				} else if (req.status === 401) {
					location.hash = "#login";
					return;
				} else {
					const msg = document.getElementById("auctionError");
					msg.textContent = "Error uploading an auction (" + req.status + ")";
				}
			}
		});
	});

}

function updateSellPageLists(req) {
	if (req.readyState === 4) {
		if (req.status === 200) {

			let data = JSON.parse(req.responseText);

			updateActiveAuctions(req);
			updateClosedAuctions(req);
			updateAvaibleArticles(req);

		} else if (req.status === 401) {
			location.hash = "#login";
			return;
		}
	}
}

function updateActiveAuctions(req) {
	if (req.readyState === 4) {
		if (req.status === 200) {
			let data = JSON.parse(req.responseText);

			let activeAuctionsDiv = document.getElementById("activeAuctionsList");
			activeAuctionsDiv.innerHTML = "";
			if (data.activeAuctions && data.activeAuctions.length > 0) {
				data.activeAuctions.forEach(a => {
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

					activeAuctionsDiv.appendChild(p);
				});
			} else {
				activeAuctionsDiv.innerHTML = "<p>No Auctions found.</p>";
			}

		} else if (req.status === 401) {
			location.hash = "#login";
			return;
		}
	}
}

function updateClosedAuctions(req) {
	if (req.readyState === 4) {
		if (req.status === 200) {
			let data = JSON.parse(req.responseText);

			let closedAuctionsDiv = document.getElementById("closedAuctionsList");
			closedAuctionsDiv.innerHTML = "";
			if (data.closedAuctions && data.closedAuctions.length > 0) {
				data.closedAuctions.forEach(a => {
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

					closedAuctionsDiv.appendChild(p);
				});
			} else {
				closedAuctionsDiv.innerHTML = "<p>No Auctions found.</p>";
			}

		} else if (req.status === 401) {
			location.hash = "#login";
			return;
		}
	}

}

function updateAvaibleArticles(req) {
	if (req.readyState === 4) {
		if (req.status === 200) {
			let data = JSON.parse(req.responseText);

			let form = document.getElementById("auctionForm");
			let noArticlesText = document.getElementById("noArticlesText");
			form.innerHTML = "";

			if (data.avaibleArticles && data.avaibleArticles.length > 0) {
				noArticlesText.innerText = "";

				let articlesContainer = document.createElement("div");
				form.appendChild(articlesContainer)
				articlesContainer.className = "articlesContainer";

				data.avaibleArticles.forEach(ar => {
					let articleBox = document.createElement("div");
					articleBox.className = "articleBox";
					articleBox.innerHTML = `
														<label>
															<input type="checkbox" name="selectedArticles" value="${ar.id}">
																<span>${ar.name} (${ar.id}) ${ar.price}$</span>
															</input>
														</label>
														<img class="articleImg" alt="article" src="Image?path=${encodeURIComponent(ar.imgUrl.replace(/\\/g, "/").trim())}"></img>
														<span>${ar.description}</span>
																			`;
					articlesContainer.appendChild(articleBox);
				});

				let auctionFormBox = document.createElement("div");
				form.appendChild(auctionFormBox);
				auctionFormBox.id = "auctionFormBox";
				auctionFormBox.innerHTML = `
									<input type="number" id="minimumIncrement" min="1" step="1" name="minimumIncrement" required placeholder="Minimum Increment:" />
									<label for="expiration">Expiration date:</label> <input type="datetime-local" id="expiration" name="expiration" required>
									<button type="submit">Upload</button>
												`;

			} else {
				noArticlesText.innerText = "Upload an article first.";
			}

		} else if (req.status === 401) {
			location.hash = "#login";
			return;
		}
	}

}