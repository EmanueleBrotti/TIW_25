package it.polimi.tiw.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import it.polimi.tiw.beans.User;

public class UserDAO {
	private Connection conn;
	
	public UserDAO (Connection conn) {
		this.conn = conn;
	}
	
	public User checkUser(String username, String password) throws SQLException {
        
		String query = "SELECT * FROM users WHERE username = ? AND password = ?";

        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setString(1, username);
        stmt.setString(2, password);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
        	User user = new User();
        	
            user.setId(rs.getInt("userid"));
            user.setUsername(rs.getString("username"));
            user.setName(rs.getString("name"));
            user.setSurname(rs.getString("surname"));
            user.setAddress(rs.getString("address"));
            return user;
        }
        	
        return null;
    }

	public User findUserById(int id) throws SQLException {
		String query = "SELECT * FROM users WHERE userId = ?";

        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
        	User user = new User();
        	
            user.setId(id);
            user.setUsername(rs.getString("username"));
            user.setName(rs.getString("name"));
            user.setSurname(rs.getString("surname"));
            user.setAddress(rs.getString("address"));
            return user;
        }
        	
		return null;
	}
}
