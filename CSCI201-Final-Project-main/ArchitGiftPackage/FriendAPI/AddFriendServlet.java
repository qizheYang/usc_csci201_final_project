package FriendAPI;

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

/**
 * Servlet implementation class AddFriendServlet
 */
@WebServlet("/AddFriendServlet")
public class AddFriendServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public AddFriendServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		response.setContentType("application/json");
		PrintWriter out = response.getWriter();
		Gson gson = new Gson();
		Connection conn = null;

		JsonObject jsonObject = gson.fromJson(request.getReader(), JsonObject.class);
		String friendUsername = jsonObject.get("friendUsername").getAsString();
		int senderUsernameID = jsonObject.get("senderUsernameID").getAsInt(); 

		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			String url = "jdbc:mysql://localhost:3306/csci201_final";
			String user = "root";
			String password = "root";

			conn = DriverManager.getConnection(url, user, password);
			
			String selectSQL = "SELECT userID FROM User WHERE username = ?";
			PreparedStatement ps = conn.prepareStatement(selectSQL);
			ps.setString(1, friendUsername);
			ResultSet rs = ps.executeQuery();
			int targetUsernameID = 0;
			

			if(rs.next()){
				targetUsernameID = rs.getInt("userID");
				String insertSQL = "INSERT INTO Friendship (userID1, userID2, friendshipStatus) VALUES (?, ?, 'accepted')";
				PreparedStatement insert = conn.prepareStatement(insertSQL);
				insert.setInt(1, senderUsernameID);        
				insert.setInt(2, targetUsernameID);    
				insert.executeUpdate();
			}

			

			JsonObject res = new JsonObject();
			res.addProperty("success", true);
			out.print(res);
		} 
		catch (Exception e) {
				e.printStackTrace();
		}

	}
}
