package API.TestAPI.src.test;

import flightAPI.*;

import java.util.List;

public class FlightTest {
    public static void main(String[] args) {
        FlightAPI api = new BookingAPI();
        List<FlightData> flights = api.getFlights("LAX", "HND", "2025-05-20");

        if (flights.isEmpty()) {
            System.out.println("No flights found.");
        } else {
            for (FlightData flight : flights) {
                System.out.println("-----------------------------");
                System.out.println(flight);
            }
        }
    }
}
