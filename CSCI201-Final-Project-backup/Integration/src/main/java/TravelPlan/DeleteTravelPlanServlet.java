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

@WebServlet(name = "DeleteTravelPlanServlet", urlPatterns = {"/deleteTravelPlan"})
public class DeleteTravelPlanServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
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
            
            QueryTravelPlan queryTP = new QueryTravelPlan();
            boolean success = queryTP.deleteTravelPlan(travelPlanId);
            
            jsonResponse.addProperty("success", success);
            if (success) {
                jsonResponse.addProperty("message", "Travel plan deleted successfully");
            } else {
                jsonResponse.addProperty("message", "Failed to delete travel plan");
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