package API.FlightAPI.src.flightAPI;

import java.util.List;

public class FlightTest {
    public static void main(String[] args) {
        FlightAPI api = new BookingAPI();

        String originIata = "SHA";  
        String destinationIata = "HND";  
        String departDate = "2025-04-20";

        List<FlightData> flights = api.getFlights(originIata, destinationIata, departDate);

                if (flights.isEmpty()) {
            System.out.println("No flights found from " + originIata + " to " + destinationIata + " on " + departDate);
        } else {
            System.out.println("Flights found from " + originIata + " to " + destinationIata + " on " + departDate + ":");
            for (FlightData flight : flights) {
                System.out.println("-----------------------------");
                System.out.println(flight);
            }
        }
    }
}