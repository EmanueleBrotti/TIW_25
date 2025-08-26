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
import java.util.List;
import java.util.stream.Collectors;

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
import it.polimi.tiw.beans.User;


@WebServlet("/SellPage")
public class SellPage extends HttpServlet {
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
		LocalDateTime loginDate = (LocalDateTime) session.getAttribute("loginDate");
		ArticleDAO articleDAO = new ArticleDAO(conn);
		OfferDAO offerDAO = new OfferDAO(conn);
		List<Auction> activeAuctions = new ArrayList<>();
		List<Auction> closedAuctions = new ArrayList<>();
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
		
		JakartaServletWebApplication webApplication = JakartaServletWebApplication.buildApplication(getServletContext());
		WebContext ctx = new WebContext(webApplication.buildExchange(request, response), request.getLocale());
		ctx.setVariable("activeAuctions", activeAuctions);
		ctx.setVariable("closedAuctions", closedAuctions);
		ctx.setVariable("avaibleArticles", avaibleArticles);
		templateEngine.process("/WEB-INF/templates/sellPage.html", ctx, response.getWriter()); 
	}

}
