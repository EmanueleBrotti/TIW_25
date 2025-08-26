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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.google.gson.Gson;

import it.polimi.tiw.DAO.ArticleDAO;
import it.polimi.tiw.DAO.AuctionDAO;
import it.polimi.tiw.DAO.OfferDAO;
import it.polimi.tiw.beans.Article;
import it.polimi.tiw.beans.Auction;
import it.polimi.tiw.beans.Offer;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.utils.Censor;


@WebServlet("/SellPage")
public class SellPage extends HttpServlet {
	
	private static final long serialVersionUID = 1L;
       
	//used to send multiple items as a single json file
	private static class UserData {
        List<Auction> activeAuctions;
        List<Auction> closedAuctions;
        List<Article> avaibleArticles;

        UserData(List<Auction> activeAuctions, List<Auction> closedAuctions, List<Article> avaibleArticles) {
            this.activeAuctions = activeAuctions;
            this.closedAuctions = closedAuctions;
            this.avaibleArticles = avaibleArticles;
        }
    }
	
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
		
		AuctionDAO auctionDAO = new AuctionDAO(conn);
		List<Auction> auctions = new ArrayList<>();
		try {
			auctions = auctionDAO.findAuctionsByUserId(user.getId());
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
		
		//time left:
		Date loginDate = (Date) session.getAttribute("loginDate");
		ArticleDAO articleDAO = new ArticleDAO(conn);
		OfferDAO offerDAO = new OfferDAO(conn);
		List<Auction> activeAuctions = new ArrayList<>();
		List<Auction> closedAuctions = new ArrayList<>();
		for (Auction a : auctions) {
			//calculate time left
			a.setTimeLeft(a.getExpiration().getTime() - loginDate.getTime());
			
			try {
				a.setArticles(articleDAO.findArticlesByAuctionId(a.getId()));
				
				List<Offer> offers = offerDAO.findOffersByAuctionId(a.getId());
				//offers ordered from highest to lowest
				offers.sort(Comparator.comparingInt(Offer::getPrice).reversed());
				Censor.censorOffers(offers);
				a.setOffers(offers);
			} catch (SQLException e) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
				return;
			}
			
			if (a.isActive()) {
				activeAuctions.add(a);
			} else {
				closedAuctions.add(a);
			}
		}
		
		//avaible articles
		List<Article> avaibleArticles = new ArrayList<>();
		try {
			avaibleArticles = articleDAO.findArticlesByUserId(user.getId()).stream().filter(Article::isAvaible).collect(Collectors.toList());
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
		
		Collections.sort(activeAuctions, Comparator.comparing(Auction::getExpiration));
		Collections.sort(closedAuctions, Comparator.comparing(Auction::getExpiration));
		
		
		UserData ud = new UserData(activeAuctions, closedAuctions, avaibleArticles);
		Gson gson = new Gson();
        String json = gson.toJson(ud);

        response.getWriter().write(json);
	}

}
