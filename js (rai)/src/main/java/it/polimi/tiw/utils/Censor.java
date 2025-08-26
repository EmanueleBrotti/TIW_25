package it.polimi.tiw.utils;

import java.util.List;

import it.polimi.tiw.beans.Article;
import it.polimi.tiw.beans.Auction;
import it.polimi.tiw.beans.Offer;
import it.polimi.tiw.beans.Purchase;
import it.polimi.tiw.beans.User;

public class Censor {
	
	static public Offer censorOffer(Offer o) {
		o.setId(-1);
		User b = o.getBuyer();
		b.setAddress(null);
		b.setName(null);
		b.setSurname(null);
		b.setId(-1);
		
		return o;
	}
	
	static public List<Offer> censorOffers(List<Offer> offers) {
		for (Offer o : offers) {
			censorOffer(o);
		}
		
		return offers;
	}
	
	static public User censorUser(User u) {
		u.setAddress(null);
		u.setName(null);
		u.setSurname(null);
		u.setId(-1);
		
		return u;
	}
	
	static public Article censorArticle(Article a) {
		a.setOwnerId(-1);
		
		return a;
	}
	
	static public List<Article> censorArticles(List<Article> articles) {
		for (Article a : articles) {
			censorArticle(a);
		}
		
		return articles;
	}
	
	static public Auction censorAuction(Auction a) {
		a.setOwnerId(-1);
		a.setBuyerId(-1);
		Censor.censorArticles(a.getArticles());
		Censor.censorOffers(a.getOffers());
		
		return a;
	}
	
	static public List<Auction> censorAuctions(List<Auction> auctions) {
		for (Auction a : auctions) {
			censorAuction(a);
		}
		
		return auctions;
	}
	
	static public Purchase censorPurchase(Purchase p) {
		censorAuction(p.getAuction());
		censorOffer(p.getOffer());
		
		return p;
	}
	
	static public List<Purchase> censorPurchases(List<Purchase> purchases) {
		
		for (Purchase p: purchases) {
			censorPurchase(p);
		}
		
		return purchases;
	}
}
