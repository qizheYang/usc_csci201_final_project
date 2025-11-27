package TravelBackend.src.com.travel.backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Properties;
import java.io.InputStream;

public class ProjectDAO {
	public boolean createProject(Project p) {
		try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")){
			Properties prop = new Properties();
			prop.load(input);
			
			String url = prop.getProperty("db.url");
			String user = prop.getProperty("db.user");
			String password = prop.getProperty("db.password");
			
			Connection conn = DriverManager.getConnection(url, user, password);
			PreparedStatement stmt = conn.prepareStatement("INSERT INTO Project (ownerId, title) VALUES (?, ?)");
			stmt.setInt(1, p.getOwnerId());
			stmt.setString(2, p.getTitle());
			
			int rows = stmt.executeUpdate();
			
			return rows > 0;
		}
		catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
}
