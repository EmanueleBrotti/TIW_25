package it.polimi.tiw.controller;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

/**
 * Servlet implementation class Image
 */
@WebServlet("/Image")
public class Image extends HttpServlet {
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

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		String userHome = System.getProperty("user.home");

		String basePath = userHome + File.separator + "TIW_PROJECT/uploads";
		File uploadBaseDir = new File(basePath);
		if (!uploadBaseDir.exists()) {
			uploadBaseDir.mkdirs();
		}
		
		String relativePath = request.getParameter("path");
        if (relativePath == null || relativePath.isEmpty()) {
        	response.sendError(HttpServletResponse.SC_BAD_REQUEST, "invalid Path.");
        	return;
        }
		
        String fullPath = basePath + File.separator + relativePath;
        File file = new File(fullPath);
        
        if (!file.getCanonicalPath().startsWith(new File(basePath).getCanonicalPath())) {
            // directory traversal attempt
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }
        
        if (!file.exists() || !file.isFile()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found");
            return;
        }
        
        String mimeType = getServletContext().getMimeType(file.getName());
        if (mimeType == null) {
            mimeType = "application/octet-stream"; //generic binary file
        }
        response.setContentType(mimeType);
        
        
		//sends the file via byte stream
        
        try (ServletOutputStream out = response.getOutputStream();
             FileInputStream in = new FileInputStream(file)) {

            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
	}

}
