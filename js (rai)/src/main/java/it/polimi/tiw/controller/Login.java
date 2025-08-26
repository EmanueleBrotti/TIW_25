package it.polimi.tiw.controller;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Date;

import com.google.gson.Gson;

import it.polimi.tiw.DAO.UserDAO;
import it.polimi.tiw.beans.User;

@WebServlet("/Login")
@MultipartConfig
public class Login extends HttpServlet {
	private static final long serialVersionUID = 1L;
    
	private Connection conn;
	
	@Override
    public void init() throws ServletException {

    	ServletContext servletContext = getServletContext();
    	String url = servletContext.getInitParameter("dbUrl");
    	String user = servletContext.getInitParameter("dbUser");
    	String password = servletContext.getInitParameter("dbPassword");
    	String driver = servletContext.getInitParameter("dbDriver");

        try {
            Class.forName(driver);
            conn = DriverManager.getConnection(url, user, password);
        } catch (SQLException | ClassNotFoundException e) {
            throw new ServletException("DB inizialization error", e);
        }
    }
	
	@Override
    public void destroy() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String username = request.getParameter("username");
		String password = request.getParameter("password");
		
		if (username==null || password==null || username.isEmpty() || password.isEmpty()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters.");
			return;
		}
		
		UserDAO userDAO = new UserDAO(conn);
		User u;
		
		try {
			u = userDAO.checkUser(username, password);
			if (u==null) { //no user found or wrong password
				response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
				return;
			}
			
			HttpSession session = request.getSession();
	        session.setAttribute("user", u);
	        session.setAttribute("loginDate", new Date());
	        response.setStatus(HttpServletResponse.SC_OK);
	        
	        Gson gson = new Gson();
	        String json = gson.toJson(u);
	        
	        response.setContentType("application/json");
	        response.getWriter().write(json);
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
	}

}
