package it.polimi.tiw.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import it.polimi.tiw.beans.Article;
import it.polimi.tiw.beans.Auction;

public class AuctionDAO {
	private Connection conn;
	
	public AuctionDAO (Connection conn) {
		this.conn = conn;
	}
	
	public List<Auction> findAuctionsByUserId(int id) throws SQLException {
		
		String query = "SELECT * FROM auctions WHERE ownerId = ?";

        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        
        List<Auction> auctions = new ArrayList<>();
        
        while (rs.next()) {
        	Auction a= new Auction();
        	a.setId(rs.getInt("auctionId"));
        	a.setOwnerId(id);
        	a.setMinimumIncrement(rs.getInt("minimumIncrement"));
        	a.setStartingPrice(rs.getInt("startingPrice"));
        	a.setActive(rs.getInt("open") != 0);
        	a.setExpiration(new Date(rs.getTimestamp("expiration").getTime()));
        	
        	int buyer = rs.getInt("buyerId");
            if (!rs.wasNull()) {
            	a.setBuyerId(buyer); //optional!
            }
            auctions.add(a);
        }
        
        return auctions;

	    }
 
		public int addAuction(LocalDateTime expiration, int minimumIncrement, int userId, int startingPrice) throws SQLException {
		
			String sql = "INSERT INTO auctions (open, expiration, minimumIncrement, ownerId, startingPrice) VALUES (?, ?, ?, ?, ?)";
			
			PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			stmt.setBoolean(1, true);
			stmt.setTimestamp(2, Timestamp.valueOf(expiration));
			stmt.setInt(3, minimumIncrement);
			stmt.setInt(4, userId);
			stmt.setInt(5, startingPrice);
	            
	        stmt.executeUpdate();
	        
	        try (ResultSet rs = stmt.getGeneratedKeys()) {
	            if (rs.next()) {
	                return rs.getInt(1);  
	            } else {
	                throw new SQLException("No id found");
	            }
	        }
		}

		public Auction findAuctionById(int id) throws SQLException {
			
			String query = "SELECT * FROM auctions WHERE auctionId = ?";
			
			PreparedStatement stmt = conn.prepareStatement(query);
	        stmt.setInt(1, id);
	        ResultSet rs = stmt.executeQuery();
			
			if (rs.next()) {
				Auction a = new Auction();
				a.setId(id);
				a.setOwnerId(rs.getInt("ownerId"));
	        	a.setMinimumIncrement(rs.getInt("minimumIncrement"));
	        	a.setStartingPrice(rs.getInt("startingPrice"));
	        	a.setActive(rs.getInt("open") != 0);
	        	a.setExpiration(new Date(rs.getTimestamp("expiration").getTime()));
	        	
	        	int buyer = rs.getInt("buyerId");
	            if (!rs.wasNull()) {
	            	a.setBuyerId(buyer); //optional!
	            }
	            return a;
			}
			
			return null;
		}

		public void closeAuction(int id) throws SQLException {
			
			String query = "UPDATE auctions SET open = ? WHERE auctionId = ?";
			PreparedStatement stmt = conn.prepareStatement(query);
			stmt.setBoolean(1, false);
			stmt.setLong(2, id);
			stmt.executeUpdate();
		}

		public List<Auction> findAuctionsByKeyword(String keyword) throws SQLException {
			String query = """
					SELECT DISTINCT au.auctionId, au.open, au.expiration, au.minimumIncrement, au.ownerId, au.buyerId, au.startingPrice
	                FROM auctions au 
	                JOIN articles ar ON au.auctionId = ar.auctionId
	                WHERE ar.name LIKE ? OR ar.description LIKE ?
					""";
			PreparedStatement stmt = conn.prepareStatement(query);
			stmt.setString(1, "%" + keyword + "%");
			stmt.setString(2, "%" + keyword + "%");
	        ResultSet rs = stmt.executeQuery();

	        List<Auction> auctions = new ArrayList<>();
	        
	        while (rs.next()) {       	
	        	Auction a= new Auction();
	        	a.setId(rs.getInt("auctionId"));
	        	a.setOwnerId(rs.getInt("ownerId"));
	        	a.setMinimumIncrement(rs.getInt("minimumIncrement"));
	        	a.setStartingPrice(rs.getInt("startingPrice"));
	        	a.setActive(rs.getInt("open") != 0);
	        	a.setExpiration(new Date(rs.getTimestamp("expiration").getTime()));
	        	
	        	int buyer = rs.getInt("buyerId");
	            if (!rs.wasNull()) {
	            	a.setBuyerId(buyer); //optional!
	            }
	            auctions.add(a);
	        }
	        
	        return auctions;
		}

	}
