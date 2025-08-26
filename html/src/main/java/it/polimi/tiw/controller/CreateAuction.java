package it.polimi.tiw.controller;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import it.polimi.tiw.DAO.ArticleDAO;
import it.polimi.tiw.DAO.AuctionDAO;
import it.polimi.tiw.beans.Article;
import it.polimi.tiw.beans.User;

/**
 * Servlet implementation class CreateAuction
 */
@WebServlet("/CreateAuction")
public class CreateAuction extends HttpServlet {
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
		HttpSession session = request.getSession(false);
		User user = (User) session.getAttribute("user");
		
		String[] articleIds = request.getParameterValues("selectedArticles");
		String minimumIncrementStr = request.getParameter("minimumIncrement");
		String expirationStr = request.getParameter("expiration");
		
		
		if (articleIds==null || articleIds.length < 1 || minimumIncrementStr==null || minimumIncrementStr.isEmpty() || expirationStr==null || expirationStr.isEmpty()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters.");
			return;
		}
		
		int minimumIncrement = 0;
		try {
			minimumIncrement = Integer.parseInt(minimumIncrementStr);
        } catch (NumberFormatException e) {
        	response.sendError(HttpServletResponse.SC_BAD_REQUEST, "increment " + minimumIncrementStr + " is not a number.");
        	return;
        }
		
		if (minimumIncrement<1) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Minimum Increment has to be positive.");
			return;
		}
		
		LocalDateTime expiration;
		try {
			expiration = LocalDateTime.parse(expirationStr);
			
			if (!expiration.isAfter(LocalDateTime.now())) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "date can't be from the past.");
	        	return;
            } 
		} catch (DateTimeParseException e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, expirationStr + " is not a valid date.");
        	return;
		}
		
		
		//checks if ids are valid, the articles exist and are owned by the user
		ArticleDAO articleDAO = new ArticleDAO(conn);
		
		List<Article> articles = new ArrayList<>();
		
		for (String aId : articleIds) {
			if (aId==null || aId.isEmpty()) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters.");
				return;
			}
			
			int articleId = 0;
			try {
				articleId = Integer.parseInt(aId);
	        } catch (NumberFormatException e) {
	        	response.sendError(HttpServletResponse.SC_BAD_REQUEST, "increment " + minimumIncrementStr + " is not a number.");
	        	return;
	        }
			
			Article a;
			try {
				a = articleDAO.findArticleById(articleId);
			} catch (SQLException e) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
				return;
			}
			
			if (a==null) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "article doesn't exist.");
	        	return;
			}
			
			if (!a.isAvaible()) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Article isn't avaible.");
				return;
			}
			
			if (a.getOwnerId() != user.getId()) {
				response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
	            return;
			}
			
			articles.add(a);
		}
		
		//create auction
		AuctionDAO auctionDAO = new AuctionDAO(conn);
		
		int auctionId = 0;
		try {
			//start transaction
			conn.setAutoCommit(false);
			
			auctionId = auctionDAO.addAuction(expiration, minimumIncrement, user.getId(), articles.stream().mapToInt(Article::getPrice).sum());
			
			for (Article a : articles) {
					articleDAO.putArticleInAuction(a.getId(), auctionId);
			}
			
			conn.commit();
		} catch (SQLException e) {
			try {
				conn.rollback();
			} catch (SQLException e1) {
			}
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		} finally {
		    try {
		        conn.setAutoCommit(true); 
		    } catch (SQLException e) {
		    	response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
				return;
		    }
		}
	
		response.sendRedirect(request.getContextPath() + "/SellPage");
	}

}
