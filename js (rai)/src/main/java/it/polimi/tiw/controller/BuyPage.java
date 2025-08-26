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
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import com.google.gson.Gson;

import it.polimi.tiw.DAO.ArticleDAO;
import it.polimi.tiw.DAO.AuctionDAO;
import it.polimi.tiw.DAO.OfferDAO;
import it.polimi.tiw.beans.Auction;
import it.polimi.tiw.beans.Offer;
import it.polimi.tiw.beans.Purchase;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.utils.Censor;

/**
 * Servlet implementation class BuyPage
 */
@WebServlet("/BuyPage")
@MultipartConfig
public class BuyPage extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private Connection conn;
	
	//used to send multiple items as a single json file
		private static class UserData {
	        List<Auction> auctions;
	        List<Purchase> purchases;

	        UserData(List<Auction> auctions, List<Purchase> purchases) {
	            this.auctions = auctions;
	            this.purchases = purchases;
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
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String keyword = request.getParameter("keyword");
		
		if (keyword==null || keyword.isEmpty()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters.");
			return;
		}
		
		response.sendRedirect(request.getContextPath() + "/BuyPage?keyword=" + keyword);
	}
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		User user = (User) session.getAttribute("user");
		
		String keyword = request.getParameter("keyword");
		
		ArticleDAO articleDAO = new ArticleDAO(conn);
		OfferDAO offerDAO = new OfferDAO(conn);
		AuctionDAO auctionDAO = new AuctionDAO(conn);
		
		List<Auction> auctions = new ArrayList<>();
		
		if (keyword != null && !keyword.isEmpty()) {
			
			
			List<Auction> allAuctions = new ArrayList<>();
			try {
				allAuctions = auctionDAO.findAuctionsByKeyword(keyword);
			} catch (SQLException e) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
				e.printStackTrace();
				return;
			}
			
			//filter all active auctions that aren't owned by the user
			auctions = allAuctions.stream()
				    .filter(Auction::isActive)
				    .filter(a -> a.getOwnerId() != user.getId())
				    .sorted(Comparator.comparing(Auction::getExpiration).reversed())
				    .toList();
			
			//time left:
			Date loginDate = (Date) session.getAttribute("loginDate");
			
			for (Auction a : auctions) {
				//calculate time left
				a.setTimeLeft(a.getExpiration().getTime() - loginDate.getTime());
				
				try {
					a.setArticles(articleDAO.findArticlesByAuctionId(a.getId()));
					
					List<Offer> offers = offerDAO.findOffersByAuctionId(a.getId());
					//offers ordered from highest to lowest
					offers.sort(Comparator.comparingInt(Offer::getPrice).reversed());
					a.setOffers(offers);
				} catch (SQLException e) {
					response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
					e.printStackTrace();
					return;
				}
				
			}
		}
		
		List<Offer> offers = new ArrayList<>();
		try {
			offers = offerDAO.findWinningOffersByUserId(user.getId());
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			e.printStackTrace();
			return;
		}
		
		List<Purchase> purchases = new ArrayList<>();
		for (Offer o : offers) {
			Purchase p = new Purchase();
			p.setOffer(o);
			
			Auction a;
			try {
				a = auctionDAO.findAuctionById(o.getAuctionId());
			} catch (SQLException e) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
				e.printStackTrace();
				return;
			}
			
			if (a==null) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
				return;
			}
			
			try {
				a.setArticles(articleDAO.findArticlesByAuctionId(a.getId()));
			} catch (SQLException e) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
				e.printStackTrace();
				return;
			}
			p.setAuction(a);
			purchases.add(p);
		}
		
		UserData ud = new UserData(Censor.censorAuctions(auctions), Censor.censorPurchases(purchases));
		Gson gson = new Gson();
        String json = gson.toJson(ud);

        response.getWriter().write(json);
	}

}
