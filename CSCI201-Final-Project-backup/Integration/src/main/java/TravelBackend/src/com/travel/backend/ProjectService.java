package TravelBackend.src.com.travel.backend;

public class ProjectService {
	private ProjectDAO dao = new ProjectDAO();
	
	public boolean handleCreate(int ownerId, String title) {
		Project project = new Project(ownerId, title);
		return dao.createProject(project);
	}
}
