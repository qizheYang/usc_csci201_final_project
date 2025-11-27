package main;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.google.gson.JsonObject;
import com.google.gson.Gson;

@WebServlet("/AddFriendServlet")
public class AddFriendServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public AddFriendServlet() {
        super();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.getWriter().append("Served at: ").append(request.getContextPath());
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        Gson gson = new Gson();

        JsonObject jsonObject = gson.fromJson(request.getReader(), JsonObject.class);
        String friendUsername = jsonObject.get("friendUsername").getAsString();
        int senderUsernameID = jsonObject.get("senderUsernameID").getAsInt(); 

        Connection conn = null;
        PreparedStatement ps = null;
        PreparedStatement insert = null;
        PreparedStatement checkStmt = null;
        ResultSet rs = null;
        ResultSet checkRs = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/csci201_final";
            String user = "root";
            String password = "root";

            conn = DriverManager.getConnection(url, user, password);

            String selectSQL = "SELECT userID FROM User WHERE username = ?";
            ps = conn.prepareStatement(selectSQL);
            ps.setString(1, friendUsername);
            rs = ps.executeQuery();

            if (!rs.next()) {
                JsonObject res = new JsonObject();
                res.addProperty("success", false);
                res.addProperty("message", "User not found");
                out.print(res);
                return;
            }

            int targetUsernameID = rs.getInt("userID");

            String checkSQL = "SELECT * FROM Friendship WHERE (userID1 = ? AND userID2 = ?) OR (userID1 = ? AND userID2 = ?)";
            checkStmt = conn.prepareStatement(checkSQL);
            checkStmt.setInt(1, senderUsernameID);
            checkStmt.setInt(2, targetUsernameID);
            checkStmt.setInt(3, targetUsernameID);
            checkStmt.setInt(4, senderUsernameID);
            checkRs = checkStmt.executeQuery();

            if (checkRs.next()) {
                JsonObject res = new JsonObject();
                res.addProperty("success", false);
                res.addProperty("message", "Friendship already exists");
                out.print(res);
                return;
            }

            String insertSQL = "INSERT INTO Friendship (userID1, userID2, friendshipStatus) VALUES (?, ?, 'accepted')";
            insert = conn.prepareStatement(insertSQL);
            insert.setInt(1, senderUsernameID);
            insert.setInt(2, targetUsernameID);
            insert.executeUpdate();

            JsonObject res = new JsonObject();
            res.addProperty("success", true);
            res.addProperty("message", "Friend added");
            response.setStatus(HttpServletResponse.SC_OK);
            out.print(res);

        } catch (Exception e) {
            e.printStackTrace();
            JsonObject errorRes = new JsonObject();
            errorRes.addProperty("success", false);
            errorRes.addProperty("message", "Internal server error");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(errorRes);
        } finally {
            try { if (rs != null) rs.close(); } catch (Exception e) {}
            try { if (checkRs != null) checkRs.close(); } catch (Exception e) {}
            try { if (ps != null) ps.close(); } catch (Exception e) {}
            try { if (checkStmt != null) checkStmt.close(); } catch (Exception e) {}
            try { if (insert != null) insert.close(); } catch (Exception e) {}
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }
}
