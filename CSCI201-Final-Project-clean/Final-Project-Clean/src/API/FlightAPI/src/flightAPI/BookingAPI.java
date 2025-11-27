package API.FlightAPI.src.flightAPI;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.*;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class BookingAPI implements FlightAPI {
    private static final String RAPIDAPI_KEY = "acd0f7a125msh39daf31dedd6bfep1f598fjsn4c1c5c108782";
    private static final String RAPIDAPI_HOST = "booking-com15.p.rapidapi.com";
    private static final String BASE_URL = "https://booking-com15.p.rapidapi.com/api/v1/flights/searchFlights";

    @Override
    public List<FlightData> getFlights(String originIata, String destinationIata, String date) {
        try {
            String url = String.format("%s?fromId=%s.AIRPORT&toId=%s.AIRPORT&departDate=%s&pageNo=1&adults=1&children=0,17&sort=BEST&cabinClass=ECONOMY&currency_code=USD",
                    BASE_URL, originIata, destinationIata, date);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("x-rapidapi-key", RAPIDAPI_KEY)
                    .header("x-rapidapi-host", RAPIDAPI_HOST)
                    .GET()
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            return parseFlightData(response.body(), 100);

        } catch (Exception e) {
            System.err.println("Error fetching flight data: " + e.getMessage());
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    private List<FlightData> parseFlightData(String jsonResponse, int maxFlights) {
        List<FlightData> result = new ArrayList<>();

        try {
            JsonObject root = JsonParser.parseString(jsonResponse).getAsJsonObject();
            if (!root.has("status") || !root.get("status").getAsBoolean()) return result;

            JsonObject data = root.getAsJsonObject("data");
            JsonArray offers = data.getAsJsonArray("flightOffers");
            if (offers == null || offers.size() == 0) return result;

            for (int i = 0; i < Math.min(offers.size(), maxFlights); i++) {
                JsonObject offer = offers.get(i).getAsJsonObject();

                JsonObject priceObj = offer.getAsJsonObject("priceBreakdown").getAsJsonObject("total");
                double price = priceObj.has("units") ? priceObj.get("units").getAsDouble() : 0.0;
                price += priceObj.has("nanos") ? priceObj.get("nanos").getAsDouble() / 1_000_000_000.0 : 0.0;
                String currencyCode = priceObj.has("currencyCode") ? priceObj.get("currencyCode").getAsString() : "USD";

                JsonArray segments = offer.getAsJsonArray("segments");
                if (segments == null || segments.size() == 0) continue;

                List<FlightLeg> legsList = new ArrayList<>();
                Set<String> marketingFlightNumbers = new LinkedHashSet<>();
                String operatorFlightNumber = null;
                String airlineName = "Unknown Airline";
                LocalDateTime departureTime = null;
                LocalDateTime arrivalTime = null;
                String duration = "N/A";
                String departureAirport = "N/A";
                String arrivalAirport = "N/A";

                for (int s = 0; s < segments.size(); s++) {
                    JsonObject segment = segments.get(s).getAsJsonObject();
                    JsonArray legs = segment.has("legs") ? segment.getAsJsonArray("legs") : new JsonArray();

                    for (int l = 0; l < legs.size(); l++) {
                        JsonObject leg = legs.get(l).getAsJsonObject();

                        LocalDateTime depTime = leg.has("departureTime") ? LocalDateTime.parse(leg.get("departureTime").getAsString()) : null;
                        LocalDateTime arrTime = leg.has("arrivalTime") ? LocalDateTime.parse(leg.get("arrivalTime").getAsString()) : null;

                        if (s == 0 && l == 0) departureTime = depTime;
                        if (s == segments.size() - 1 && l == legs.size() - 1) arrivalTime = arrTime;

                        JsonObject flightInfo = leg.has("flightInfo") ? leg.getAsJsonObject("flightInfo") : null;
                        String marketingCarrier = "N/A";
                        String operatingCarrier = null;
                        String flightNumber = "N/A";

                        if (flightInfo != null && flightInfo.has("carrierInfo")) {
                            JsonObject carrierInfo = flightInfo.getAsJsonObject("carrierInfo");
                            marketingCarrier = carrierInfo.has("marketingCarrier") ? carrierInfo.get("marketingCarrier").getAsString() : "N/A";
                            operatingCarrier = carrierInfo.has("operatingCarrier") ? carrierInfo.get("operatingCarrier").getAsString() : marketingCarrier;
                        }

                        if (flightInfo != null && flightInfo.has("flightNumber")) {
                            flightNumber = flightInfo.get("flightNumber").getAsString();
                        }

                        // airline name based on operating carrier match
                        if (leg.has("carriersData")) {
                            JsonArray carriersData = leg.getAsJsonArray("carriersData");
                            for (int cd = 0; cd < carriersData.size(); cd++) {
                                JsonObject carrier = carriersData.get(cd).getAsJsonObject();
                                if (carrier.has("code") && carrier.has("name")) {
                                    String code = carrier.get("code").getAsString();
                                    if (code.equals(operatingCarrier)) {
                                        airlineName = carrier.get("name").getAsString();
                                        break;
                                    }
                                }
                            }
                        }

                        String fullFlightNum = marketingCarrier + flightNumber;
                        if (marketingCarrier.equals(operatingCarrier)) {
                            operatorFlightNumber = fullFlightNum;
                        }
                        marketingFlightNumbers.add(fullFlightNum);

                        JsonObject depAirportObj = leg.has("departureAirport") ? leg.getAsJsonObject("departureAirport") : null;
                        JsonObject arrAirportObj = leg.has("arrivalAirport") ? leg.getAsJsonObject("arrivalAirport") : null;

                        String originCode = depAirportObj != null && depAirportObj.has("code") ? depAirportObj.get("code").getAsString() : "N/A";
                        String destCode = arrAirportObj != null && arrAirportObj.has("code") ? arrAirportObj.get("code").getAsString() : "N/A";

                        if (s == 0 && l == 0) departureAirport = originCode;
                        if (s == segments.size() - 1 && l == legs.size() - 1) arrivalAirport = destCode;

                        FlightLeg legData = new FlightLeg(originCode, destCode, depTime, arrTime, flightNumber, marketingCarrier, operatingCarrier, null);
                        legsList.add(legData);
                    }

                    if (s == 0 && segment.has("totalTime")) {
                        long totalSeconds = segment.get("totalTime").getAsLong();
                        duration = formatDuration(totalSeconds);
                    }
                }

                int stops = Math.max(legsList.size() - 1, 0);

                // Build flight number string
                String finalFlightNumber;
                if (stops > 0) {
                    finalFlightNumber = String.join(" & ", marketingFlightNumbers);
                } else {
                    List<String> sorted = new ArrayList<>(marketingFlightNumbers);
                    final String opFlight = operatorFlightNumber;
                    sorted.sort((a, b) -> {
                        if (a.equals(opFlight)) return -1;
                        if (b.equals(opFlight)) return 1;
                        return a.compareTo(b);
                    });
                    finalFlightNumber = String.join("/", sorted);
                }

                // Check for duplicates
                boolean duplicate = false;
                for (FlightData existing : result) {
                    if (existing.getDepartureTime().equals(departureTime) &&
                            existing.getArrivalTime().equals(arrivalTime)) {
                        duplicate = true;
                        if (price < existing.getPrice()) {
                            existing.setPrice(price);
                            existing.setCurrencyCode(currencyCode);
                        }
                        break;
                    }
                }

                if (!duplicate) {
                    FlightData fd = new FlightData(
                            airlineName,
                            departureTime,
                            arrivalTime,
                            duration,
                            stops,
                            price,
                            currencyCode,
                            finalFlightNumber
                    );
                    for (FlightLeg leg : legsList) fd.addLeg(leg);
                    result.add(fd);
                }
            }

        } catch (Exception e) {
            System.err.println("Error parsing flight data: " + e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    private String formatDuration(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        return String.format("%dh %02dm", hours, minutes);
    }
}
