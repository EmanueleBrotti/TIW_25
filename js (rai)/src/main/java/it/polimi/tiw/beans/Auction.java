package it.polimi.tiw.beans;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Auction {
	private int id;
	private int ownerId;
	private Integer buyerId; //optional
	private boolean active;
	private Date expiration;
	private int startingPrice;
	private int minimumIncrement;
	private List<Article> articles = new ArrayList<>();
	private List<Offer> offers = new ArrayList<>();
	
	private Long timeLeft;
	
	public Long getTimeLeft() {
		return timeLeft;
	}
	
	public void setTimeLeft(Long timeLeft) {
		this.timeLeft = timeLeft;
	}
	
	public List<Article> getArticles() {
		return articles;
	}
	
	public void setArticles(List<Article> articles) {
		this.articles = articles;
	}
	
	public List<Offer> getOffers() {
		return offers;
	}
	
	public void setOffers(List<Offer> offers) {
		this.offers = offers;
	}
	
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public int getOwnerId() {
		return ownerId;
	}
	public void setOwnerId(int ownerId) {
		this.ownerId = ownerId;
	}
	public Integer getBuyerId() {
		return buyerId;
	}
	public void setBuyerId(Integer buyerId) {
		this.buyerId = buyerId;
	}
	public boolean isActive() {
		return active;
	}
	public void setActive(boolean active) {
		this.active = active;
	}
	public Date getExpiration() {
		return expiration;
	}
	public void setExpiration(Date expiration) {
		this.expiration = expiration;
	}
	public int getStartingPrice() {
		return startingPrice;
	}
	public void setStartingPrice(int startingPrice) {
		this.startingPrice = startingPrice;
	}
	public int getMinimumIncrement() {
		return minimumIncrement;
	}
	public void setMinimumIncrement(int minimumIncrement) {
		this.minimumIncrement = minimumIncrement;
	}
	
}
