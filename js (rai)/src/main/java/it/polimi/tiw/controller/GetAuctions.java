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
import it.polimi.tiw.beans.User;
import it.polimi.tiw.utils.Censor;

/**
 * Servlet implementation class GetAuctions
 */
@WebServlet("/GetAuctions")
public class GetAuctions extends HttpServlet {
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
       
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		User user = (User) session.getAttribute("user");
		
		String[] ids = request.getParameterValues("id");
		if (ids == null || ids.length == 0) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters.");
			return;
		}
		
		List<Auction> auctions = new ArrayList<>();
		AuctionDAO auctionDAO = new AuctionDAO(conn);
		for(String id : ids){
			if (id==null || id.isEmpty()) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters.");
				return;
			}
			
			int auctionId = 0;
			try {
				auctionId = Integer.parseInt(id);
	        } catch (NumberFormatException e) {
	        	response.sendError(HttpServletResponse.SC_BAD_REQUEST, id + " is not a number.");
	        	return;
	        }
			
			Auction a = null;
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
				Collections.sort(offers, Comparator.comparing(Offer::getDate).reversed());
				a.setOffers(offers);
			} catch (SQLException e) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
				return;
			}
			
			if (a.getOwnerId()!=user.getId()) {
				Censor.censorAuction(a);
			}
			
			auctions.add(a);
		}
		
		Gson gson = new Gson();
        String json = gson.toJson(auctions);

        response.getWriter().write(json);
	}

}
