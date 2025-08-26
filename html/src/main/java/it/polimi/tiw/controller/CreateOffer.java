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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import it.polimi.tiw.DAO.ArticleDAO;
import it.polimi.tiw.DAO.AuctionDAO;
import it.polimi.tiw.DAO.OfferDAO;
import it.polimi.tiw.DAO.UserDAO;
import it.polimi.tiw.beans.Auction;
import it.polimi.tiw.beans.Offer;
import it.polimi.tiw.beans.User;

/**
 * Servlet implementation class CreateOffer
 */
@WebServlet("/CreateOffer")
public class CreateOffer extends HttpServlet {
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
		String priceStr = request.getParameter("price");
		
		if (auctionIdStr==null || auctionIdStr.isEmpty() || priceStr==null || priceStr.isEmpty()) {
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
		
		int price = 0;
		try {
			price = Integer.parseInt(priceStr);
        } catch (NumberFormatException e) {
        	response.sendError(HttpServletResponse.SC_BAD_REQUEST, priceStr + " is not a number.");
        	return;
        }
		if (price<1) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Price has to be positive.");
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
		
		if (a.getOwnerId() == user.getId()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Can't add an offer to your own auction.");
        	return;
			
		}
		
		if (!a.isActive()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Auction is closed.");
			return;
		}
		
		UserDAO userDAO = new UserDAO(conn);
		try {
			User u = userDAO.findUserById(user.getId());
			if (u==null) {
				response.sendRedirect(request.getContextPath() + "/Logout");
				return;
			}
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}

		//check if price is correct		
		OfferDAO offerDAO = new OfferDAO(conn);	
		try {		
		List<Offer> offers = offerDAO.findOffersByAuctionId(a.getId());
		//offers ordered 
		Collections.sort(offers, Comparator.comparing(Offer::getDate).reversed());
		
		if (price < a.getStartingPrice()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Price is too low.");
			return;
		}
		
		if (!offers.isEmpty() && price < offers.getFirst().getPrice() + a.getMinimumIncrement()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Price is too low.");
			return;
		}
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
		
		try {
			offerDAO.addOffer(user.getId(), auctionId, price, LocalDateTime.now());
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
		
		response.sendRedirect(request.getContextPath() + "/AuctionDetails?auctionId=" + auctionId);
	}

}
