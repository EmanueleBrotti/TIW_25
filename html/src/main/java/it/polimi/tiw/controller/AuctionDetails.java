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
import java.util.List;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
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
 * Servlet implementation class AuctionDetails
 */
@WebServlet("/AuctionDetails")
public class AuctionDetails extends HttpServlet {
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
		LocalDateTime loginDate = (LocalDateTime) session.getAttribute("loginDate");
		a.setTimeLeft(Duration.between(loginDate, a.getExpiration()));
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

		JakartaServletWebApplication webApplication = JakartaServletWebApplication.buildApplication(getServletContext());
		WebContext ctx = new WebContext(webApplication.buildExchange(request, response), request.getLocale());
		ctx.setVariable("isAuctionOwner", user.getId() == a.getOwnerId());
		ctx.setVariable("auction", a);
		ctx.setVariable("auctionOwner", u);
		
		templateEngine.process("/WEB-INF/templates/auctionDetails.html", ctx, response.getWriter()); 
		
	}

}
