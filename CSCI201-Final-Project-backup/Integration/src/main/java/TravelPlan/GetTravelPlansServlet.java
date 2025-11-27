package TravelPlan;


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

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
@WebServlet(name = "GetTravelPlanServlet", urlPatterns = {"/getTravelPlan"})
public class GetTravelPlansServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String sqlUsername = "root";
    private static final String sqlPassword = "root";
    private static final String URL = String.format("jdbc:mysql://localhost:3306/csci201_final?user=%s&password=%s", sqlUsername, sqlPassword);

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();

        try {
            String userIdStr = request.getParameter("userID");
            if (userIdStr == null || userIdStr.isEmpty()) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "No user ID provided");
                out.print(jsonResponse.toString());
                return;
            }

            int userId = Integer.parseInt(userIdStr);
            JsonArray travelPlans = getTravelPlansForUser(userId);

            jsonResponse.addProperty("success", true);
            jsonResponse.add("travelPlans", travelPlans);
        }
        catch (Exception e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Error: " + e.getMessage());
        }

        out.print(jsonResponse.toString());
        out.flush();
    }

    private JsonArray getTravelPlansForUser(int userId) {
        JsonArray travelPlans = new JsonArray();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(URL);

            String sql = "SELECT tp.*, g.groupName FROM TravelPlan tp " +
                    "LEFT JOIN Group_ g ON tp.groupID = g.groupID " +
                    "WHERE tp.ownerID = ? OR tp.groupID IN (" +
                    "    SELECT groupID FROM User_Group WHERE userID = ?" +
                    ") ORDER BY tp.dateCreated DESC";

            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, userId);

            rs = ps.executeQuery();

            while (rs.next()) {
                JsonObject plan = new JsonObject();
                plan.addProperty("travelPlanID", rs.getInt("travelPlanID"));
                plan.addProperty("groupID", rs.getInt("groupID"));
                plan.addProperty("ownerID", rs.getInt("ownerID"));
                plan.addProperty("planTitle", rs.getString("planTitle"));
                plan.addProperty("planDescription", rs.getString("planDescription"));
                plan.addProperty("dateCreated", rs.getTimestamp("dateCreated").toString());
                plan.addProperty("finalizedStatus", rs.getBoolean("finalizedStatus"));

                // Add group name if the plan is associated with a group
                if (rs.getObject("groupName") != null) {
                    plan.addProperty("groupName", rs.getString("groupName"));
                }

                travelPlans.add(plan);
            }
        }
        catch (SQLException e) {
            System.out.println("Error in getTravelPlansForUser: " + e.getMessage());
        }
        finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            }
            catch (SQLException e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }

        return travelPlans;
    }
}