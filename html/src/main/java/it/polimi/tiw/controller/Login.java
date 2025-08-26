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
import java.time.LocalDateTime;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import it.polimi.tiw.DAO.UserDAO;
import it.polimi.tiw.beans.User;

@WebServlet("/Login")
public class Login extends HttpServlet {
	private static final long serialVersionUID = 1L;
    
	private Connection conn;
	private TemplateEngine templateEngine;
	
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
		String error = request.getParameter("error");
		
		JakartaServletWebApplication webApplication = JakartaServletWebApplication.buildApplication(getServletContext());
		WebContext ctx = new WebContext(webApplication.buildExchange(request, response), request.getLocale());
		
		if (error!=null) {
			try {
				int errorCode = Integer.parseInt(error);
				ctx.setVariable("errorCode", errorCode);
			} catch (NumberFormatException e) {
				
			}
		}

		templateEngine.process("/WEB-INF/templates/login.html", ctx, response.getWriter());
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String username = request.getParameter("username");
		String password = request.getParameter("password");
		
		if (username==null || password==null || username.isEmpty() || password.isEmpty()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters.");
			return;
		}
		
		UserDAO userDAO = new UserDAO(conn);
		User u;
		
		try {
			u = userDAO.checkUser(username, password);
			if (u==null) { //no user found or wrong password
				response.sendRedirect(request.getContextPath() + "/Login?error=400");
				return;
			}
			
			HttpSession session = request.getSession();
	        session.setAttribute("user", u);
	        session.setAttribute("loginDate", LocalDateTime.now());
	        response.sendRedirect(request.getContextPath() + "/Home");
			return;
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
		
	}

}
