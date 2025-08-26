package it.polimi.tiw.controller;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import it.polimi.tiw.DAO.ArticleDAO;
import it.polimi.tiw.DAO.UserDAO;
import it.polimi.tiw.beans.User;

@WebServlet("/CreateArticle")
@MultipartConfig(
	    fileSizeThreshold = 1024 * 1024, // 1MB
	    maxFileSize = 15 * 1024 * 1024,   // 15MB
	    maxRequestSize = 16 * 1024 * 1024 // 16MB
	)
public class CreateArticle extends HttpServlet {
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
		
		String name = request.getParameter("name");
		String description = request.getParameter("description");
		String priceStr = request.getParameter("price");
		Part imagePart = request.getPart("image");
		
		InputStream imageStream = null;
		String mimeType = null;
		String filename = "";
		if (imagePart != null) {
			imageStream = imagePart.getInputStream();
			filename = imagePart.getSubmittedFileName();
			mimeType = getServletContext().getMimeType(filename);			
		}
		
		if (imageStream == null || (imageStream.available()==0) || !mimeType.startsWith("image/") || name==null || name.isEmpty() || description==null || description.isEmpty() || priceStr==null || priceStr.isEmpty()) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters.");
			return;
		}
		
		if (description.length() > 200) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Description is too long.");
			return;
		}
		
		if (name.length() > 45) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Name is too long.");
			return;
		}
		
		int price = 0;
		try {
            price = Integer.parseInt(priceStr);
        } catch (NumberFormatException e) {
        	response.sendError(HttpServletResponse.SC_BAD_REQUEST, "price " + priceStr + " is not a number.");
        	return;
        }
		
		if (price<1) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Price has to be positive.");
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
		
		//image upload
		
		//base directory
		String userHome = System.getProperty("user.home");

		String uploadBasePath = userHome + File.separator + "TIW_PROJECT/uploads";
		File uploadBaseDir = new File(uploadBasePath);
		if (!uploadBaseDir.exists()) {
			uploadBaseDir.mkdirs();
		}
		
		// User directory
		File userDir = new File(uploadBasePath + File.separator + user.getId());
		if (!userDir.exists()) {
		    userDir.mkdir();
		}
		
		//i'm using UUID to avoid duplicated names
		String ext = ""; //extracts file extention
		int i = filename.lastIndexOf('.');
		if (i > 0) {
		    ext = filename.substring(i);
		}

		String relativePath = user.getId() + File.separator + "img_" + UUID.randomUUID() + ext;

		imagePart.write(uploadBasePath + File.separator + relativePath);
		
		ArticleDAO articleDAO = new ArticleDAO(conn);
		try {
			articleDAO.addArticle(user.getId(), price, name, description, relativePath);
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Something went wrong with the database.");
			return;
		}
		
		response.sendRedirect(request.getContextPath() + "/SellPage");
	}

}
