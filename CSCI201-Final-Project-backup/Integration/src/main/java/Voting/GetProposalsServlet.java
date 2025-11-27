package Voting;

import java.io.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

@WebServlet("/getProposals")
public class GetProposalsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String sqlUsername = "root";
    private static final String sqlPassword = "root";
    private static final String URL = String.format("jdbc:mysql://localhost:3306/csci201_final?user=%s&password=%s", sqlUsername, sqlPassword);

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();

        String pollIDStr = request.getParameter("pollID");

        if (pollIDStr == null) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Missing pollID");
            out.print(jsonResponse);
            return;
        }

        int pollID = Integer.parseInt(pollIDStr);
        JsonArray proposals = new JsonArray();

        try (
            Connection conn = DriverManager.getConnection(URL);
            PreparedStatement ps = conn.prepareStatement("SELECT optionID, title, description FROM PollOption WHERE pollID = ?")
        ) {
            ps.setInt(1, pollID);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                JsonObject proposal = new JsonObject();
                proposal.addProperty("optionID", rs.getInt("optionID"));
                proposal.addProperty("title", rs.getString("title"));
                proposal.addProperty("description", rs.getString("description"));
                proposals.add(proposal);
            }

            jsonResponse.addProperty("success", true);
            jsonResponse.add("proposals", proposals);

        } catch (Exception e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Error: " + e.getMessage());
        }

        out.print(jsonResponse);
        out.flush();
    }
}
