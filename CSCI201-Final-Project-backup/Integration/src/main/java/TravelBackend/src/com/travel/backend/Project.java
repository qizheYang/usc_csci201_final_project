package TravelBackend.src.com.travel.backend;

public class Project {
	private int projectId;
	private int ownerId;
	private String title;
	
	public Project(int ownerId, String title) {
		this.ownerId = ownerId;
		this.title = title;
	}
	
	public int getProjectId() {
		return projectId;
	}
	
	public void setProjectId(int projectId) {
		this.projectId = projectId;
	}
	
	public int getOwnerId() {
		return ownerId;
	}
	
	public void setOwnerId(int ownerId) {
		this.ownerId = ownerId;
	}
	
	public String getTitle() {
		return title;
	}
	
	public void setTitle(String title) {
		this.title = title;
	}
}
