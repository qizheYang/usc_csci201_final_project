package TravelPlan;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.InputStreamReader;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import model.QueryTravelPlan;
import model.TravelPlan;
@WebServlet(name = "EditTravelPlanServlet", urlPatterns = {"/editTravelPlan"})
public class EditTravelPlanServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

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

            QueryTravelPlan queryTP = new QueryTravelPlan();
            TravelPlan travelPlan = queryTP.getTravelPlan(travelPlanId);

            if (travelPlan != null) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("travelPlanID", travelPlan.getTravelPlanID());
                jsonResponse.addProperty("planTitle", travelPlan.getPlanTitle());
                jsonResponse.addProperty("planDescription", travelPlan.getPlanDescription());
                jsonResponse.addProperty("finalizedStatus", travelPlan.isFinalizedStatus());
                
                if (travelPlan.getLocation() != null) {
                    jsonResponse.addProperty("location", travelPlan.getLocation());
                }
                
                jsonResponse.addProperty("costEstimate", travelPlan.getCostEstimate());
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Travel plan not found");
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
            double costEstimate = 0.0;
            
            if (jsonObject.has("location") && !jsonObject.get("location").isJsonNull() && !jsonObject.get("location").getAsString().isEmpty()) {
                location = jsonObject.get("location").getAsString();
            }
            
            if (jsonObject.has("costEstimate") && !jsonObject.get("costEstimate").isJsonNull() && !jsonObject.get("costEstimate").getAsString().isEmpty()) {
                costEstimate = jsonObject.get("costEstimate").getAsDouble();
            }

            QueryTravelPlan queryTP = new QueryTravelPlan();
            boolean success = queryTP.updateTravelPlan(travelPlanId, planTitle, planDescription, finalizedStatus, 
                                                      location, costEstimate);

            jsonResponse.addProperty("success", success);
            if (success) {
                jsonResponse.addProperty("message", "Travel plan updated successfully");
            } else {
                jsonResponse.addProperty("message", "Failed to update travel plan");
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