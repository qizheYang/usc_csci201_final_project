package Models;
import java.sql.*;

public class QueryTravelPlan {
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } 
        catch (ClassNotFoundException e) {
            System.err.println("QueryTravelPlan: ClassNotFoundException. " + e.getMessage());
        }
    }
    private static final String sqlUsername = "root";
    private static final String sqlPassword = "root";
    private static final String URL = String.format("jdbc:mysql://localhost:3306/csci201_final?user=%s&password=%s", sqlUsername, sqlPassword);
    Connection conn = null;
    PreparedStatement ps = null;

    public boolean createTravelPlan(int groupID, int ownerID, String planTitle, String planDescription, 
                                    String location, double costEstimate) {
        try {
            conn = DriverManager.getConnection(URL);
            ps = conn.prepareStatement(
                "INSERT INTO TravelPlan (groupID, ownerID, planTitle, planDescription, finalizedStatus, " +
                "location, costEstimate) VALUES (?, ?, ?, ?, ?, ?, ?)");
            ps.setInt(1, groupID);
            ps.setInt(2, ownerID);
            ps.setString(3, planTitle);
            ps.setString(4, planDescription);
            ps.setBoolean(5, false);
            ps.setString(6, location);
            ps.setDouble(7, costEstimate);

            int affectedRows =  ps.executeUpdate();
            return affectedRows > 0;
        }
        catch (SQLException sqle) {
            System.out.println("Error in QueryTravelPlan.createTravelPlan() " + sqle.getMessage());
            return false;
        }
        finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            }
            catch (SQLException sqle) {
                System.out.println("Error in QueryTravelPlan.createTravelPlan() finally block" + sqle.getMessage());
            }
        }
    }

    public boolean deleteTravelPlan(int travelPlanId) {
        try {
            conn = DriverManager.getConnection(URL);
            ps = conn.prepareStatement("DELETE FROM TravelPlan WHERE travelPlanID = ?");
            ps.setInt(1, travelPlanId);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        }
        catch (SQLException sqle) {
            System.out.println("Error in QueryTravelPlan.deleteTravelPlan() " + sqle.getMessage());
            return false;
        }
        finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException sqle) {
                System.out.println("Error in QueryTravelPlan.deleteTravelPlan() finally block" + sqle.getMessage());
            }
        }
    }

    public boolean updateTravelPlan(int travelPlanId, String planTitle, String planDescription, 
                                    boolean finalizedStatus, String location, double costEstimate) {
        try {
            conn = DriverManager.getConnection(URL);
            ps = conn.prepareStatement(
                "UPDATE TravelPlan SET planTitle = ?, planDescription = ?, finalizedStatus = ?, " +
                "location = ?, costEstimate = ? WHERE travelPlanID = ?");
            ps.setString(1, planTitle);
            ps.setString(2, planDescription);
            ps.setBoolean(3, finalizedStatus);
            ps.setString(4, location);
            ps.setDouble(5, costEstimate);
            ps.setInt(6, travelPlanId);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        }
        catch (SQLException sqle) {
            System.out.println("Error in QueryTravelPlan.updateTravelPlan() " + sqle.getMessage());
            return false;
        }
        finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException sqle) {
                System.out.println("Error in QueryTravelPlan.updateTravelPlan() finally block" + sqle.getMessage());
            }
        }
    }

    public TravelPlan getTravelPlan(int travelPlanId) {
        TravelPlan travelPlan = null;
        try {
            conn = DriverManager.getConnection(URL);
            ps = conn.prepareStatement("SELECT * FROM TravelPlan WHERE travelPlanID = ?");
            ps.setInt(1, travelPlanId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                travelPlan = new TravelPlan(
                        rs.getInt("groupID"),
                        rs.getInt("ownerID"),
                        rs.getString("planTitle"),
                        rs.getString("planDescription")
                );
                travelPlan.setTravelPlanID(rs.getInt("travelPlanID"));
                travelPlan.setFinalizedStatus(rs.getBoolean("finalizedStatus"));
                if (rs.getTimestamp("dateCreated") != null) {
                    travelPlan.setDateCreated(rs.getTimestamp("dateCreated"));
                }
                
                travelPlan.setLocation(rs.getString("location"));
                travelPlan.setCostEstimate(rs.getDouble("costEstimate"));
            }
            rs.close();
            return travelPlan;
        }
        catch (SQLException sqle) {
            System.out.println("Error in QueryTravelPlan.getTravelPlan() " + sqle.getMessage());
            return null;
        }
        finally {
            try {
                if (ps != null) {
                    ps.close();
                }
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException sqle) {
                System.out.println("Error in QueryTravelPlan.getTravelPlan() finally block" + sqle.getMessage());
            }
        }
    }
}