package TravelBackend.src.com.travel.backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Properties;
import java.io.InputStream;

public class ProjectDAO {
    public boolean createProject(Project p) {
        try {
            String url = "jdbc:mysql://localhost:3306/csci201_finalProject";
            String user = "root";
            String password = "root";

            Connection conn = DriverManager.getConnection(url, user, password);
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO Project (ownerId, title) VALUES (?, ?)");
            stmt.setInt(1, p.getOwnerId());
            stmt.setString(2, p.getTitle());

            int rows = stmt.executeUpdate();

            return rows > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}