package it.polimi.tiw.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import it.polimi.tiw.beans.Article;

public class ArticleDAO {
private Connection conn;
	
	public ArticleDAO (Connection conn) {
		this.conn = conn;
	}
	
	public List<Article> findArticlesByUserId(int id) throws SQLException {
		String query = "SELECT * FROM articles WHERE ownerId = ?";

        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        
        List<Article> articles = new ArrayList<>();
        
        while (rs.next()) {
        	Article a = new Article();
        	a.setId(rs.getInt("articleId"));
        	a.setOwnerId(id);
        	
        	int auctionId = rs.getInt("auctionId");
            if (!rs.wasNull()) {
            	a.setAuctionId(auctionId); //optional!
            }
        	
        	a.setPrice(rs.getInt("price"));
        	a.setName(rs.getString("name"));
        	a.setDescription(rs.getString("description"));
        	a.setImgUrl(rs.getString("imgUrl"));
        	a.setAvaible(rs.getInt("avaible") != 0);
        	articles.add(a);
        }
        
        return articles;
	}
	
	public List<Article> findArticlesByAuctionId(int id) throws SQLException {
		String query = "SELECT * FROM articles WHERE auctionId = ?";

        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        
        List<Article> articles = new ArrayList<>();
        
        while (rs.next()) {
        	Article a = new Article();
        	a.setId(rs.getInt("articleId"));
        	a.setOwnerId(rs.getInt("ownerId"));
        	a.setAuctionId(id);
        	a.setPrice(rs.getInt("price"));
        	a.setName(rs.getString("name"));
        	a.setDescription(rs.getString("description"));
        	a.setImgUrl(rs.getString("imgUrl"));
        	a.setAvaible(rs.getInt("avaible") != 0);
        	articles.add(a);
        }
        
        return articles;
	}

	public void addArticle(int id, int price, String name, String description, String imgUrl) throws SQLException {

		String sql = "INSERT INTO articles (ownerId, price, name, description, imgUrl, avaible) VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        stmt.setInt(2, price);
        stmt.setString(3, name);
        stmt.setString(4, description);
        stmt.setString(5, imgUrl);
        stmt.setBoolean(6, true); 
            
        stmt.executeUpdate();

	}

	public Article findArticleById(int id) throws SQLException {
		
		String query = "SELECT * FROM articles WHERE articleId = ?";

        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
		
		if (rs.next()) {
			Article a = new Article();
        	a.setId(id);
        	a.setOwnerId(rs.getInt("ownerId"));
        	
        	int auctionId = rs.getInt("auctionId");
            if (!rs.wasNull()) {
            	a.setAuctionId(auctionId); //optional!
            }
            
        	a.setPrice(rs.getInt("price"));
        	a.setName(rs.getString("name"));
        	a.setDescription(rs.getString("description"));
        	a.setImgUrl(rs.getString("imgUrl"));
        	a.setAvaible(rs.getInt("avaible") != 0);
        	return a;
		}
		
		return null;
	}

	public void putArticleInAuction(int articleId, int auctionId) throws SQLException {
		String query = "UPDATE articles SET auctionId = ?, avaible = ? WHERE articleId = ?";
		
		PreparedStatement stmt = conn.prepareStatement(query); 
		stmt.setLong(1, auctionId);
		stmt.setBoolean(2, false);
		stmt.setLong(3, articleId);
		
		stmt.executeUpdate();
		
	}
}
