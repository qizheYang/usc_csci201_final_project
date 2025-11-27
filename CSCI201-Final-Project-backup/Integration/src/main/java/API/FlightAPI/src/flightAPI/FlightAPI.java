package API.FlightAPI.src.flightAPI;

import java.util.List;

public interface FlightAPI {
    List<FlightData> getFlights(String originIata, String destinationIata, String date);
}
