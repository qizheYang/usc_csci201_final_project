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

@WebServlet("/voteForProposal")
public class VoteForProposalServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();

        try (BufferedReader reader = request.getReader()) {
            JsonObject requestBody = JsonParser.parseReader(reader).getAsJsonObject();

            int pollID = requestBody.get("pollID").getAsInt();
            int optionID = requestBody.get("optionID").getAsInt();
            int userID = requestBody.get("userID").getAsInt();

            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/csci201_final", "root", "root");

            String checkQuery = "SELECT voteID FROM Vote WHERE pollID = ? AND userID = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, pollID);
            checkStmt.setInt(2, userID);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                String updateQuery = "UPDATE Vote SET optionID = ?, voteDate = ? WHERE voteID = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                updateStmt.setInt(1, optionID);
                updateStmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                updateStmt.setInt(3, rs.getInt("voteID"));
                updateStmt.executeUpdate();
                jsonResponse.addProperty("message", "Vote updated.");
            } else {
                String insertQuery = "INSERT INTO Vote (pollID, optionID, userID) VALUES (?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                insertStmt.setInt(1, pollID);
                insertStmt.setInt(2, optionID);
                insertStmt.setInt(3, userID);
                insertStmt.executeUpdate();
                jsonResponse.addProperty("message", "Vote submitted.");
            }

            jsonResponse.addProperty("success", true);
            conn.close();

        } catch (Exception e) {
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("message", "Error: " + e.getMessage());
        }

        out.print(jsonResponse);
        out.flush();
    }
}
