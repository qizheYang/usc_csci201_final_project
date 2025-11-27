package main;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.*;

@WebServlet("/api/flights")
public class FlightServlet extends HttpServlet {

    private static final String API_KEY = "acd0f7a125msh39daf31dedd6bfep1f598fjsn4c1c5c108782";
    private static final String API_HOST = "booking-com15.p.rapidapi.com";
    private static final String BASE_URL = "https://booking-com15.p.rapidapi.com/api/v1/flights/searchFlights";

    private final HttpClient client = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String from = request.getParameter("from");
        String to = request.getParameter("to");
        String date = request.getParameter("date");

        if (from == null || to == null || date == null || from.isEmpty() || to.isEmpty() || date.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Missing parameters: from, to, date");
            return;
        }

        String url = String.format("%s?fromId=%s.AIRPORT&toId=%s.AIRPORT&departDate=%s&pageNo=1&adults=1&children=0,17&sort=BEST&cabinClass=ECONOMY&currency_code=USD",
                BASE_URL, from, to, date);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("x-rapidapi-key", API_KEY)
                .header("x-rapidapi-host", API_HOST)
                .GET()
                .build();

        try {
            HttpResponse<String> httpResponse = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            JsonObject root = JsonParser.parseString(httpResponse.body()).getAsJsonObject();
            JsonObject data = root.getAsJsonObject("data");
            JsonArray offers = data.getAsJsonArray("flightOffers");
            JsonArray results = new JsonArray();

            if (offers != null) {
                for (int i = 0; i < Math.min(offers.size(), 10); i++) {
                    JsonObject offer = offers.get(i).getAsJsonObject();
                    JsonObject priceObj = offer.getAsJsonObject("priceBreakdown").getAsJsonObject("total");
                    double price = priceObj.get("units").getAsDouble();
                    String currency = priceObj.get("currencyCode").getAsString();

                    JsonArray segments = offer.getAsJsonArray("segments");
                    if (segments == null || segments.size() == 0) continue;

                    JsonObject firstLeg = segments.get(0).getAsJsonObject().getAsJsonArray("legs").get(0).getAsJsonObject();
                    JsonObject lastLeg = segments.get(segments.size() - 1).getAsJsonObject()
                            .getAsJsonArray("legs").get(segments.get(segments.size() - 1).getAsJsonObject()
                            .getAsJsonArray("legs").size() - 1).getAsJsonObject();

                    String departure = firstLeg.get("departureTime").getAsString();
                    String arrival = lastLeg.get("arrivalTime").getAsString();
                    String duration = segments.get(0).getAsJsonObject().get("totalTime").getAsString();

                    String airline = "Unknown";
                    JsonArray carriers = firstLeg.getAsJsonArray("carriersData");
                    if (carriers != null && carriers.size() > 0) {
                        airline = carriers.get(0).getAsJsonObject().get("name").getAsString();
                    }

                    Set<String> flightNumbers = new LinkedHashSet<>();
                    List<String> legs = new ArrayList<>();
                    int stops = 0;

                    for (int j = 0; j < segments.size(); j++) {
                        JsonArray segmentLegs = segments.get(j).getAsJsonObject().getAsJsonArray("legs");
                        for (int k = 0; k < segmentLegs.size(); k++) {
                            JsonObject leg = segmentLegs.get(k).getAsJsonObject();
                            String origin = leg.getAsJsonObject("departureAirport").get("code").getAsString();
                            String dest = leg.getAsJsonObject("arrivalAirport").get("code").getAsString();
                            legs.add(origin + " → " + dest);

                            JsonObject carrierInfo = leg.getAsJsonObject("flightInfo").getAsJsonObject("carrierInfo");
                            String marketing = carrierInfo.get("marketingCarrier").getAsString();
                            String flightNo = leg.getAsJsonObject("flightInfo").get("flightNumber").getAsString();
                            flightNumbers.add(marketing + flightNo);

                            stops++;
                        }
                    }
                    stops = Math.max(0, stops - 1);

                    JsonObject flightResult = new JsonObject();
                    flightResult.addProperty("airline", airline);
                    flightResult.addProperty("departure", departure);
                    flightResult.addProperty("arrival", arrival);
                    flightResult.addProperty("duration", formatDuration(duration));
                    flightResult.addProperty("stops", stops);
                    flightResult.addProperty("flightNumber", String.join(" / ", flightNumbers));
                    flightResult.addProperty("price", price);

                    JsonArray legsJson = new JsonArray();
                    for (String leg : legs) {
                        legsJson.add(leg);
                    }
                    flightResult.add("legs", legsJson);

                    results.add(flightResult);
                }
            }

            response.setContentType("application/json");
            PrintWriter out = response.getWriter();
            out.write(gson.toJson(results));
            out.flush();

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Internal error: " + e.getMessage());
        }
    }

    private String formatDuration(String totalSecondsStr) {
        try {
            long totalSeconds = Long.parseLong(totalSecondsStr);
            long hours = totalSeconds / 3600;
            long minutes = (totalSeconds % 3600) / 60;
            return String.format("%dh %02dm", hours, minutes);
        } catch (NumberFormatException e) {
            return totalSecondsStr;
        }
    }
}