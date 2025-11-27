package model;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/Register")
public class Register extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        PrintWriter out = resp.getWriter();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            // insert password for sql database at ___
            conn = DriverManager
                    .getConnection("jdbc:mysql://localhost/csci201_final?user=root&password=root");

            String sqlStatement = "SELECT * FROM user WHERE username = ?";
            ps = conn.prepareStatement(sqlStatement);
            ps.setString(1, username);

            rs = ps.executeQuery();
            if (rs.next()) {
                out.println("invalid");
            } else {
                out.println("valid");
                sqlStatement = "INSERT INTO users (username, password) VALUES (?, ?)";
                ps = conn.prepareStatement(sqlStatement);
                ps.setString(1, username);
                ps.setString(2, password);
                ps.executeUpdate();
            }
            System.out.println();

        } catch (SQLException sqle) {
            System.out.println("SQLException: " + sqle.getMessage());
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException sqle) {
                System.out.println("sqle: " + sqle.getMessage());
            }
        }
    }
}
