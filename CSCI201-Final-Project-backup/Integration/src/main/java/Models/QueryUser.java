package Models;
import java.sql.*;

public class QueryUser {
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } 
        catch (ClassNotFoundException e) {
            System.err.println("QueryUser: ClassNotFoundException. " + e.getMessage());
        }
    }
    private static final String sqlUsername = "root";
    private static final String sqlPassword = "root";
    private static final String URL = String.format("jdbc:mysql://localhost:3306/csci201_final?user=%s&password=%s", sqlUsername, sqlPassword);

    public int getUserId(String username) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        int userId = -1;
        
        try {
            conn = DriverManager.getConnection(URL);
            ps = conn.prepareStatement("SELECT userID FROM User WHERE username = ?");
            ps.setString(1, username);
            
            rs = ps.executeQuery();
            if (rs.next()) {
                userId = rs.getInt("userID");
            }
            
            return userId;
        }
        catch (SQLException sqle) {
            System.out.println("Error in QueryUser.getUserId(): " + sqle.getMessage());
            return -1;
        }
        finally {
            try {
                if (rs != null) {
                	rs.close();
                }
                if (ps != null) {
                	ps.close();
                }
                if (conn != null) {
                	conn.close();
                }
            } catch (SQLException sqle) {
                System.out.println("Error closing resources in QueryUser.getUserId(): " + sqle.getMessage());
            }
        }
    }
}