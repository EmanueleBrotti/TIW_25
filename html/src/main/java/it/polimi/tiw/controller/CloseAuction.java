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
import java.time.Duration;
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
import it.polimi.tiw.DAO.OfferDAO;
import it.polimi.tiw.beans.Article;
import it.polimi.tiw.beans.Auction;
import it.polimi.tiw.beans.User;

/**
 * Servlet implementation class CloseAuction
 */
@WebServlet("/CloseAuction")
public class CloseAuction extends HttpServlet {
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
		
		String auctionIdStr = request.getParameter("auctionId");
		
		if (auctionIdStr==null || auctionIdStr.isEmpty()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "missing parameter.");
			return;
		}
		
		int auctionId = 0;
		try {
			auctionId = Integer.parseInt(auctionIdStr);
        } catch (NumberFormatException e) {
        	response.sendError(HttpServletResponse.SC_BAD_REQUEST, auctionIdStr + " is not a number.");
        	return;
        }
		
		AuctionDAO auctionDAO = new AuctionDAO(conn);
		Auction a;
		try {
			a = auctionDAO.findAuctionById(auctionId);
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
		if (a==null) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Auction not found.");
			return;
		}
		
		//auction already closed
		if (!a.isActive()) {
			response.sendRedirect(request.getContextPath() + "/AuctionDetails?auctionId=" + auctionId);
			return;
		}
		
		if (a.getOwnerId() != user.getId()) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied.");
	        return;
			
		}
		
		LocalDateTime loginDate = (LocalDateTime) session.getAttribute("loginDate");
		//hasn't expired yet
		if (a.getExpiration().isAfter(loginDate)) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Auction hasn't expired yet.");
        	return;
		}
		
		try {
			auctionDAO.closeAuction(auctionId);
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
	
		response.sendRedirect(request.getContextPath() + "/AuctionDetails?auctionId=" + auctionId);
	}

}
