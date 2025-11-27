package TravelPlan;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.InputStreamReader;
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

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

@WebServlet(name = "EditTravelPlanServlet", urlPatterns = {"/editTravelPlan"})
public class EditTravelPlanServlet extends HttpServlet {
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
            String travelPlanIdStr = request.getParameter("travelPlanId");
            if (travelPlanIdStr == null || travelPlanIdStr.isEmpty()) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "No travel plan ID provided");
                out.print(jsonResponse.toString());
                return;
            }

            int travelPlanId = Integer.parseInt(travelPlanIdStr);
            
            // Fetch travel plan with owner info
            Connection conn = null;
            PreparedStatement ps = null;
            ResultSet rs = null;
            
            try {
                conn = DriverManager.getConnection(URL);
                String sql = "SELECT tp.*, u.username as ownerUsername " +
                             "FROM TravelPlan tp " +
                             "LEFT JOIN User u ON tp.ownerID = u.userID " +
                             "WHERE tp.travelPlanID = ?";
                ps = conn.prepareStatement(sql);
                ps.setInt(1, travelPlanId);
                rs = ps.executeQuery();
                
                if (rs.next()) {
                    jsonResponse.addProperty("success", true);
                    jsonResponse.addProperty("travelPlanID", rs.getInt("travelPlanID"));
                    jsonResponse.addProperty("ownerID", rs.getInt("ownerID"));
                    jsonResponse.addProperty("ownerUsername", rs.getString("ownerUsername"));
                    jsonResponse.addProperty("planTitle", rs.getString("planTitle"));
                    jsonResponse.addProperty("planDescription", rs.getString("planDescription"));
                    jsonResponse.addProperty("dateCreated", rs.getTimestamp("dateCreated").toString());
                    jsonResponse.addProperty("finalizedStatus", rs.getBoolean("finalizedStatus"));
                    
                    if (rs.getString("location") != null) {
                        jsonResponse.addProperty("location", rs.getString("location"));
                    }
                    
                    if (rs.getString("costEstimate") != null) {
                        jsonResponse.addProperty("costEstimate", rs.getString("costEstimate"));
                    }
                } else {
                    jsonResponse.addProperty("success", false);
                    jsonResponse.addProperty("message", "Travel plan not found");
                }
            } catch (SQLException e) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Database error: " + e.getMessage());
            } finally {
                try {
                    if (rs != null) rs.close();
                    if (ps != null) ps.close();
                    if (conn != null) conn.close();
                } catch (SQLException e) {
                    System.out.println("Error closing resources: " + e.getMessage());
                }
            }
        }
        catch (Exception e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Error: " + e.getMessage());
        }

        out.print(jsonResponse.toString());
        out.flush();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();

        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(request.getInputStream()));
            StringBuilder requestBody = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                requestBody.append(line);
            }
            in.close();

            JsonObject jsonObject = JsonParser.parseString(requestBody.toString()).getAsJsonObject();
            int travelPlanId = jsonObject.get("travelPlanId").getAsInt();
            String planTitle = jsonObject.get("planTitle").getAsString();
            String planDescription = jsonObject.get("planDescription").getAsString();
            boolean finalizedStatus = jsonObject.get("finalizedStatus").getAsBoolean();


            String location = null;
            String costEstimate = null;
            
            if (jsonObject.has("location") && !jsonObject.get("location").isJsonNull() && !jsonObject.get("location").getAsString().isEmpty()) {
                location = jsonObject.get("location").getAsString();
            }
            
            if (jsonObject.has("costEstimate") && !jsonObject.get("costEstimate").isJsonNull() && !jsonObject.get("costEstimate").getAsString().isEmpty()) {
                costEstimate = jsonObject.get("costEstimate").getAsString();
            }

            // Update travel plan in database
            Connection conn = null;
            PreparedStatement ps = null;
            
            try {
                conn = DriverManager.getConnection(URL);
                String sql = "UPDATE TravelPlan SET planTitle = ?, planDescription = ?, finalizedStatus = ?, location = ?, costEstimate = ? WHERE travelPlanID = ?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, planTitle);
                ps.setString(2, planDescription);
                ps.setBoolean(3, finalizedStatus);
                ps.setString(4, location);
                ps.setString(5, costEstimate);
                ps.setInt(6, travelPlanId);
                
                int rowsAffected = ps.executeUpdate();
                
                if (rowsAffected > 0) {
                    jsonResponse.addProperty("success", true);
                    jsonResponse.addProperty("message", "Travel plan updated successfully");
                } else {
                    jsonResponse.addProperty("success", false);
                    jsonResponse.addProperty("message", "Failed to update travel plan");
                }
            } catch (SQLException e) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Database error: " + e.getMessage());
            } finally {
                try {
                    if (ps != null) ps.close();
                    if (conn != null) conn.close();
                } catch (SQLException e) {
                    System.out.println("Error closing resources: " + e.getMessage());
                }
            }
        }
        catch (Exception e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Error: " + e.getMessage());
        }

        out.print(jsonResponse.toString());
        out.flush();
    }
}