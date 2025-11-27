package Models;
import java.io.IOException;

import java.io.PrintWriter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.google.gson.JsonObject;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


@WebServlet(name = "GetUserIdServlet", urlPatterns = {"/getUserId"})
public class GetUserIdServlet extends HttpServlet {
	static {
	    try {
	        Class.forName("com.mysql.cj.jdbc.Driver");
	    } 
	    catch (ClassNotFoundException e) {
	        System.err.println("QueryUser: ClassNotFoundException. " + e.getMessage());
	    }
	}
    private static final long serialVersionUID = 1L;
    private static final String sqlUsername = "root";
    private static final String sqlPassword = "root";
    private static final String URL = String.format("jdbc:mysql://localhost:3306/csci201_final?user=%s&password=%s", sqlUsername, sqlPassword);
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();
        
        String username = request.getParameter("username");
        if (username == null || username.isEmpty()) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "missing username");
            out.print(jsonResponse.toString());
            return;
        }
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            conn = DriverManager.getConnection(URL);
            String sql = "SELECT userID FROM User WHERE username = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            
            rs = ps.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("userID");
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("userId", userId);
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "User not found");
            }
        } catch (SQLException e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Error in GetUserIdServlet finally block: " + e.getMessage());
            }
        }
        
        out.print(jsonResponse.toString());
        out.flush();
    }
}