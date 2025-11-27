package Utils.src.database;

import java.sql.*;
import model.QueryTravelPlan;
public class TestDBConnection {
    // MySQL
    private static final String sqlUsername = "root";
    private static final String sqlPassword = "root";
    private static final String URL = String.format("jdbc:mysql://localhost:3306/csci201_final?user=%s&password=%s", sqlUsername, sqlPassword);

    public static void main(String[] args){
        //testReadUsers();
        //testCreateTravelPlan();
        //testDeleteTravelPlan();
//        testUpdateTravelPlan();
    }
    private static void testReadUsers() {
        try {
            Connection connection = DriverManager.getConnection(URL);
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery("select * from TravelPlan");

            while(rs.next()) {
                 System.out.println("userID = " + rs.getInt("userID"));
                 System.out.println("userName = " + rs.getString("userName"));
                 System.out.println("passWord = " + rs.getString("lastName"));
                 System.out.println("firstName = " + rs.getString("firstName"));
                 System.out.println("lastName = " + rs.getString("lastName"));
                 System.out.println("lastLoginTime = " + rs.getDate("lastLoginTime"));
                }
            rs.close();
            statement.close();
            connection.close();
        } catch (SQLException e) {
            System.out.println("Error reading users: " + e.getMessage());
        }
    }

//    private static void testCreateTravelPlan() {
//        int groupID = 1;
//        int ownerID = 1;
//        String planTitle = "Test Plan Title 1";
//        String planDescription = "Test planDescription1";
//
//
//        QueryTravelPlan queryTP = new QueryTravelPlan();
//        boolean success = queryTP.createTravelPlan(groupID, ownerID, planTitle, planDescription);
//
//        if (success) {
//            try {
//                Connection connection = DriverManager.getConnection(URL);
//                Statement statement = connection.createStatement();
//                ResultSet rs = statement.executeQuery("SELECT * FROM TravelPlan WHERE planTitle = 'Test Plan Title 1'");
//
//                if (rs.next()) {
//                    System.out.println("Successfully created travel plan:");
//                    System.out.println("travelPlanID = " + rs.getInt("travelPlanID"));
//                    System.out.println("groupID = " + rs.getInt("groupID"));
//                    System.out.println("ownerID = " + rs.getInt("ownerID"));
//                    System.out.println("planTitle = " + rs.getString("planTitle"));
//                    System.out.println("planDescription = " + rs.getString("planDescription"));
//                    System.out.println("finalizedStatus = " + rs.getBoolean("finalizedStatus"));
//                }
//                rs.close();
//                statement.close();
//                connection.close();
//            } catch (SQLException sqle) {
//                System.out.println(sqle.getMessage());
//            }
//        } else {
//            System.out.println("Travel plan creation error.");
//        }
//    }

    private static void testDeleteTravelPlan() {
        int travelPlanID = 1;
        QueryTravelPlan queryTP = new QueryTravelPlan();

        try {
            Connection connection = DriverManager.getConnection(URL);
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery("SELECT * FROM TravelPlan WHERE travelPlanID = " + travelPlanID);

            if (rs.next()) {
                System.out.println("Found travel plan ID: " + travelPlanID);
                System.out.println("Plan title: " + rs.getString("planTitle"));

                boolean deleteSuccess = queryTP.deleteTravelPlan(travelPlanID);

                if (deleteSuccess) {
                    System.out.println("Successfully deleted travel plan");

                    Statement verifyStatement = connection.createStatement();
                    ResultSet verifyRs = verifyStatement.executeQuery("SELECT * FROM TravelPlan WHERE travelPlanID = " + travelPlanID);
                    if (!verifyRs.next()) {
                        System.out.println("Travel plan no longer exists in database");
                    } else {
                        System.out.println("Travel plan still exists in database after deletion");
                    }
                    verifyRs.close();
                    verifyStatement.close();
                }
                else {
                    System.out.println("Failed to delete travel plan");
                }
            }
            else {
                System.out.println("Travel plan with ID " + travelPlanID + " not found");
            }

            rs.close();
            statement.close();
            connection.close();
        } catch (SQLException sqle) {
            System.out.println("Error during delete test: " + sqle.getMessage());
        }
    }

//    private static void testUpdateTravelPlan() {
//        int travelPlanID = 2;
//        String updatedTitle = "Updated Plan Title";
//        String updatedDescription = "This is the updated description";
//        boolean finalizedStatus = true;
//
//        QueryTravelPlan queryTP = new QueryTravelPlan();
//
//        try {
//            Connection connection = DriverManager.getConnection(URL);
//            Statement statement = connection.createStatement();
//            ResultSet rs = statement.executeQuery("SELECT * FROM TravelPlan WHERE travelPlanID = " + travelPlanID);
//
//            if (rs.next()) {
//                System.out.println("Found travel plan ID: " + travelPlanID);
//                System.out.println("Original title: " + rs.getString("planTitle"));
//                System.out.println("Original description: " + rs.getString("planDescription"));
//                System.out.println("Original status: " + rs.getBoolean("finalizedStatus"));
//
//                boolean updateSuccess = queryTP.updateTravelPlan(travelPlanID, updatedTitle, updatedDescription, finalizedStatus);
//
//                if (updateSuccess) {
//                    System.out.println("Successfully updated travel plan");
//
//                    ResultSet verifyRs = statement.executeQuery("SELECT * FROM TravelPlan WHERE travelPlanID = " + travelPlanID);
//                    if (verifyRs.next()) {
//                        String retrievedTitle = verifyRs.getString("planTitle");
//                        String retrievedDescription = verifyRs.getString("planDescription");
//                        boolean retrievedStatus = verifyRs.getBoolean("finalizedStatus");
//
//                        System.out.println("Retrieved updated travel plan:");
//                        System.out.println("travelPlanID = " + travelPlanID);
//                        System.out.println("planTitle = " + retrievedTitle);
//                        System.out.println("planDescription = " + retrievedDescription);
//                        System.out.println("finalizedStatus = " + retrievedStatus);
//
//                        boolean updatedCorrectly = retrievedTitle.equals(updatedTitle) &&
//                                retrievedDescription.equals(updatedDescription) &&
//                                retrievedStatus == finalizedStatus;
//
//                        if (updatedCorrectly) {
//                            System.out.println("Travel plan was updated correctly");
//                        } else {
//                            System.out.println("Travel plan was not updated correctly");
//                        }
//                    } else {
//                        System.out.println("Could not find the travel plan after update");
//                    }
//                    verifyRs.close();
//                } else {
//                    System.out.println("Failed to update travel plan");
//                }
//            } else {
//                System.out.println("Travel plan with ID " + travelPlanID + " not found");
//            }
//
//            rs.close();
//            statement.close();
//            connection.close();
//        } catch (SQLException sqle) {
//            System.out.println("Error during update test: " + sqle.getMessage());
//        }
//    }
}