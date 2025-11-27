package main;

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

@WebServlet(name = "CreateTravelPlanServlet", urlPatterns = {"/createTravelPlan"})
public class CreateTravelPlanServlet extends HttpServlet {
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
            System.out.println("Received JSON: " + jsonObject.toString());

            if (!jsonObject.has("groupID") || jsonObject.get("groupID").isJsonNull()
                    || !jsonObject.has("username") || jsonObject.get("username").isJsonNull()
                    || !jsonObject.has("planTitle") || jsonObject.get("planTitle").isJsonNull()) {

                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Missing required fields (groupID, username, or planTitle).");
                out.print(jsonResponse.toString());
                out.flush();
                return;
            }

            int groupID = jsonObject.get("groupID").getAsInt();
            String planTitle = jsonObject.get("planTitle").getAsString();
            String planDescription = jsonObject.has("planDescription") && !jsonObject.get("planDescription").isJsonNull()
                    ? jsonObject.get("planDescription").getAsString()
                    : "";
            String username = jsonObject.get("username").getAsString();

            String location = jsonObject.has("location") && !jsonObject.get("location").isJsonNull()
                    ? jsonObject.get("location").getAsString()
                    : null;

            double costEstimate = 0.0;
            if (jsonObject.has("costEstimate") && !jsonObject.get("costEstimate").isJsonNull()
                    && !jsonObject.get("costEstimate").getAsString().isEmpty()) {
                try {
                    costEstimate = jsonObject.get("costEstimate").getAsDouble();
                } catch (NumberFormatException e) {
                    costEstimate = 0.0;
                }
            }

            QueryUser queryUser = new QueryUser();
            int ownerID = queryUser.getUserId(username);

            QueryTravelPlan queryTP = new QueryTravelPlan();
            boolean success = queryTP.createTravelPlan(groupID, ownerID, planTitle, planDescription, location, costEstimate);

            if (success) {
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Travel plan created successfully");
            } else {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("message", "Failed to create travel plan");
            }

        } catch (Exception e) {
            e.printStackTrace(); // useful for server logs
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Error: " + e.getMessage());
        }

        out.print(jsonResponse.toString());
        out.flush();
    }
}
