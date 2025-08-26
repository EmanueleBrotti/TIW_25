package it.polimi.tiw.beans;

public class Article {
	private int id;
	private int ownerId;
	private Integer auctionId;
	private boolean avaible;
	private int price;
	private String name;
	private String description;
	private String imgUrl;
	
	public int getId() {
		return id;
	}
	public void setId(int articleId) {
		this.id = articleId;
	}
	public int getOwnerId() {
		return ownerId;
	}
	public void setOwnerId(int ownerId) {
		this.ownerId = ownerId;
	}
	public int getAuctionId() {
		return auctionId;
	}
	public void setAuctionId(int auctionId) {
		this.auctionId = auctionId;
	}
	public boolean isAvaible() {
		return avaible;
	}
	public void setAvaible(boolean avaible) {
		this.avaible = avaible;
	}
	public int getPrice() {
		return price;
	}
	public void setPrice(int price) {
		this.price = price;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getImgUrl() {
		return imgUrl;
	}
	public void setImgUrl(String imgUrl) {
		this.imgUrl = imgUrl;
	}
}
