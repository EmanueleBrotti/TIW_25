package it.polimi.tiw.controller;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import com.google.gson.Gson;

import it.polimi.tiw.DAO.ArticleDAO;
import it.polimi.tiw.DAO.AuctionDAO;
import it.polimi.tiw.DAO.OfferDAO;
import it.polimi.tiw.DAO.UserDAO;
import it.polimi.tiw.beans.Article;
import it.polimi.tiw.beans.Auction;
import it.polimi.tiw.beans.Offer;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.utils.Censor;

/**
 * Servlet implementation class AuctionDetails
 */
@WebServlet("/AuctionDetails")
public class AuctionDetails extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private Connection conn;
	
	//used to send multiple items as a single json file
		private static class AuctionData {
	        boolean isAuctionOwner;
	        Auction auction;
	        User auctionOwner;
	        User buyer; //optional, only if user is owner and auction is ended

	        AuctionData(boolean isAuctionOwner, Auction auction, User auctionOwner) {
	            this.isAuctionOwner = isAuctionOwner;
	            this.auction = auction;
	            this.auctionOwner = auctionOwner;
	        }
	        
	        void setBuyer(User buyer) {
	        	this.buyer = buyer;
	        }
	    }
	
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

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		User user = (User) session.getAttribute("user");
		
		String auctionIdStr = request.getParameter("auctionId");
        if (auctionIdStr == null || auctionIdStr.isEmpty()) {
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
		
		//calculate time left
		Date loginDate = (Date) session.getAttribute("loginDate");
		a.setTimeLeft(a.getExpiration().getTime() - loginDate.getTime());
		ArticleDAO articleDAO = new ArticleDAO(conn);
		OfferDAO offerDAO = new OfferDAO(conn);
		
		try {
			a.setArticles(articleDAO.findArticlesByAuctionId(a.getId()));
			
			List<Offer> offers = offerDAO.findOffersByAuctionId(a.getId());
			//offers ordered 
			Collections.sort(offers, Comparator.comparing(Offer::getDate).reversed());
			a.setOffers(offers);
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
		
		//find auction owner's nickname
		UserDAO userDAO = new UserDAO(conn);
		User u;
		try {
			u = userDAO.findUserById(a.getOwnerId());
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
		if (u==null) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Auction's owner not found.");
			return;
		}
		
		//links the buyer informations only if the auction owner is requesting them and has the right to do so
		User buyer = null;
		if (user.getId() == a.getOwnerId() && !a.isActive() && !a.getOffers().isEmpty()) {
			buyer = new User(a.getOffers().getFirst().getBuyer());
		}
		AuctionData auctionData = new AuctionData((user.getId() == a.getOwnerId()), Censor.censorAuction(a), Censor.censorUser(u));
		if (buyer != null) {
			auctionData.setBuyer(buyer);
		}
		
		Gson gson = new Gson();
        String json = gson.toJson(auctionData);

        response.getWriter().write(json);
		
	}

}
