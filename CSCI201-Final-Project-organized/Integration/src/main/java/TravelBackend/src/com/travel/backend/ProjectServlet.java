package TravelBackend.src.com.travel.backend;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.*;

@WebServlet ("/createProject")
public class ProjectServlet extends HttpServlet{
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
		BufferedReader reader = request.getReader();
		StringBuilder json = new StringBuilder();
		String line;
		
		while ((line = reader.readLine()) != null) {
			json.append(line);
		}
		
		String body = json.toString();
		String title = body.split("\"title\":\"")[1].split("\"")[0];
		int ownerId = Integer.parseInt(body.split("\"ownerId\":")[1].split("}")[0]);
		
		ProjectService service = new ProjectService();
		boolean created = service.handleCreate(ownerId, title);
		
		response.setContentType("application/json");
		response.getWriter().write("{\"success\":" + created + "}");
	}
}
