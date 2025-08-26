package it.polimi.tiw.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import it.polimi.tiw.beans.Offer;
import it.polimi.tiw.beans.User;

public class OfferDAO {
	
	private Connection conn;
	
	public OfferDAO(Connection conn) {
		this.conn = conn;
	}
	
	public List<Offer> findOffersByAuctionId(int id) throws SQLException {
		String query = """
			    SELECT o.offerId, o.buyerId, o.auctionId, o.price, o.date,
			           u.userId, u.username, u.name, u.surname, u.address
			    FROM offers o
			    JOIN users u ON o.buyerId = u.userId
			    WHERE o.auctionId = ?
			""";
		
		PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        
        List<Offer> offers = new ArrayList<>();
        
        while (rs.next()) {
        	Offer o = new Offer();
        	
        	o.setId(rs.getInt("offerId"));
        	o.setAuctionId(id);
        	o.setPrice(rs.getInt("price"));
        	o.setDate(new Date(rs.getTimestamp("date").getTime()));

        	User u = new User();
            u.setId(rs.getInt("userId"));
            u.setUsername(rs.getString("username"));
            u.setName(rs.getString("name"));
            u.setSurname(rs.getString("surname"));
            u.setAddress(rs.getString("address"));

            o.setBuyer(u);

            offers.add(o);
        }
        
        return offers;
	}

	public void addOffer(int ownerId, int auctionId, int price, LocalDateTime date) throws SQLException {
		String sql = "INSERT INTO offers (buyerId, auctionId, price, date) VALUES (?, ?, ?, ?)";
		PreparedStatement stmt = conn.prepareStatement(sql);
		stmt.setInt(1, ownerId);
		stmt.setInt(2, auctionId);
		stmt.setInt(3, price);
		stmt.setTimestamp(4, Timestamp.valueOf(date));
		
        stmt.executeUpdate();
	}

	public List<Offer> findWinningOffersByUserId(int id) throws SQLException {
		//auction has to be closed and the offer price has to be the maximum from that auction
		String query = """
			    SELECT o.*, u.*
				FROM offers o
				JOIN auctions a ON o.auctionId = a.auctionId
				JOIN users u ON o.buyerId = u.userId
				WHERE a.open = false
				AND o.buyerId = ?
				AND o.price = (
				    SELECT MAX(o2.price)
				    FROM offers o2
				    WHERE o2.auctionId = o.auctionId
				);
				""";

		PreparedStatement stmt = conn.prepareStatement(query);		
		stmt.setInt(1, id);
		ResultSet rs = stmt.executeQuery();
		
        List<Offer> offers = new ArrayList<>();
        
        while (rs.next()) {
        	Offer o = new Offer();
        	
        	o.setId(rs.getInt("offerId"));
        	o.setAuctionId(rs.getInt("auctionId"));
        	o.setPrice(rs.getInt("price"));
        	o.setDate(new Date(rs.getTimestamp("date").getTime()));

        	User u = new User();
            u.setId(id);
            u.setUsername(rs.getString("username"));
            u.setName(rs.getString("name"));
            u.setSurname(rs.getString("surname"));
            u.setAddress(rs.getString("address"));

            o.setBuyer(u);

            offers.add(o);
        }
        
        return offers;
	}
}
