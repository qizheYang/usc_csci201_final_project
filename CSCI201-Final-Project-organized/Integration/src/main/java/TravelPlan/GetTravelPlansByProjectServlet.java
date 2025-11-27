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

@WebServlet("/getTravelPlansByProject")
public class GetTravelPlansByProjectServlet extends HttpServlet {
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
            String projectIdStr = request.getParameter("projectId");
            if (projectIdStr == null || projectIdStr.isEmpty()) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Missing project ID");
                out.print(jsonResponse.toString());
                return;
            }

            int projectId = Integer.parseInt(projectIdStr);
            JsonArray travelPlans = getTravelPlansByProject(projectId);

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

    private JsonArray getTravelPlansByProject(int projectId) {
        JsonArray travelPlans = new JsonArray();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DriverManager.getConnection(URL);
            String sql = "SELECT tp.*, u.username AS ownerUsername FROM TravelPlan tp " +
                         "LEFT JOIN User u ON tp.ownerID = u.userID " +
                         "WHERE tp.projectId = ? " +
                         "ORDER BY tp.dateCreated DESC";

            ps = conn.prepareStatement(sql);
            ps.setInt(1, projectId);
            rs = ps.executeQuery();

            while (rs.next()) {
                JsonObject plan = new JsonObject();
                plan.addProperty("travelPlanID", rs.getInt("travelPlanID"));
                plan.addProperty("ownerID", rs.getInt("ownerID"));
                plan.addProperty("ownerUsername", rs.getString("ownerUsername"));
                plan.addProperty("planTitle", rs.getString("planTitle"));
                plan.addProperty("planDescription", rs.getString("planDescription"));
                
                if (rs.getTimestamp("dateCreated") != null) {
                    plan.addProperty("dateCreated", rs.getTimestamp("dateCreated").toString());
                }
                
                plan.addProperty("finalizedStatus", rs.getBoolean("finalizedStatus"));
                
                if (rs.getString("location") != null) {
                    plan.addProperty("location", rs.getString("location"));
                }
                
                plan.addProperty("costEstimate", rs.getDouble("costEstimate"));
                
                travelPlans.add(plan);
            }
        }
        catch (SQLException e) {
            System.out.println("Error in getTravelPlansByProject: " + e.getMessage());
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