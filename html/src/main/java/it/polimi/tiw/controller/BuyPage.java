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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import it.polimi.tiw.DAO.ArticleDAO;
import it.polimi.tiw.DAO.AuctionDAO;
import it.polimi.tiw.DAO.OfferDAO;
import it.polimi.tiw.beans.Article;
import it.polimi.tiw.beans.Auction;
import it.polimi.tiw.beans.Offer;
import it.polimi.tiw.beans.Purchase;
import it.polimi.tiw.beans.User;

/**
 * Servlet implementation class BuyPage
 */
@WebServlet("/BuyPage")
public class BuyPage extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private TemplateEngine templateEngine;
	private Connection conn;
	
	@Override
	public void init() throws ServletException {

		ServletContext servletContext = getServletContext();
		String url = servletContext.getInitParameter("dbUrl");
		String user = servletContext.getInitParameter("dbUser");
		String password = servletContext.getInitParameter("dbPassword");
		String driver = servletContext.getInitParameter("dbDriver");

		JakartaServletWebApplication webApplication = JakartaServletWebApplication.buildApplication(servletContext);    
		WebApplicationTemplateResolver templateResolver = new WebApplicationTemplateResolver(webApplication);

		templateResolver.setTemplateMode(TemplateMode.HTML);
		this.templateEngine = new TemplateEngine();
		this.templateEngine.setTemplateResolver(templateResolver);
		templateResolver.setSuffix(".html");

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
			LocalDateTime loginDate = (LocalDateTime) session.getAttribute("loginDate");
			
			for (Auction a : auctions) {
				//calculate time left
				a.setTimeLeft(Duration.between(loginDate, a.getExpiration()));
				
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
		
		JakartaServletWebApplication webApplication = JakartaServletWebApplication.buildApplication(getServletContext());
		WebContext ctx = new WebContext(webApplication.buildExchange(request, response), request.getLocale());
		ctx.setVariable("auctions", auctions);
		ctx.setVariable("purchases", purchases);
		templateEngine.process("/WEB-INF/templates/buyPage.html", ctx, response.getWriter()); 
	}

}
