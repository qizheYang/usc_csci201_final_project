package main;

import com.google.gson.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/api/hotels")
public class HotelServlet extends HttpServlet {

    private static final String RAPIDAPI_KEY = "acd0f7a125msh39daf31dedd6bfep1f598fjsn4c1c5c108782";
    private static final String RAPIDAPI_HOST = "hotels4.p.rapidapi.com";
    private static final String GEOCODE_API_KEY = "c89f096c6efb45f6a70007253746d7b2";

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String city = request.getParameter("city");
        String checkInDate = request.getParameter("checkInDate");
        String checkOutDate = request.getParameter("checkOutDate");

        if (city == null || checkInDate == null || checkOutDate == null ||
                city.isEmpty() || checkInDate.isEmpty() || checkOutDate.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Missing one or more required query parameters: city, checkInDate, checkOutDate");
            return;
        }

        String destinationId = getDestinationId(city);
        if (destinationId == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("Could not resolve destination for: " + city);
            return;
        }

        List<JsonObject> hotelList = fetchHotels(destinationId, city, checkInDate, checkOutDate);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.write(gson.toJson(hotelList));
    }

    private String getDestinationId(String city) {
        try {
            String url = "https://hotels4.p.rapidapi.com/locations/v3/search?q=" +
                    URLEncoder.encode(city, StandardCharsets.UTF_8) + "&locale=en_US";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("X-RapidAPI-Key", RAPIDAPI_KEY)
                    .header("X-RapidAPI-Host", RAPIDAPI_HOST)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray results = json.getAsJsonArray("sr");

            if (results.size() > 0) {
                return results.get(0).getAsJsonObject().get("gaiaId").getAsString();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private List<JsonObject> fetchHotels(String destinationId, String city, String checkInDate, String checkOutDate) {
        List<JsonObject> hotels = new ArrayList<>();
        int maxDesired = 10;

        try {
            JsonObject body = new JsonObject();
            body.addProperty("currency", "USD");
            body.addProperty("locale", "en_US");

            JsonObject destination = new JsonObject();
            destination.addProperty("regionId", destinationId);
            body.add("destination", destination);

            JsonObject checkIn = parseDateToJson(checkInDate);
            JsonObject checkOut = parseDateToJson(checkOutDate);
            body.add("checkInDate", checkIn);
            body.add("checkOutDate", checkOut);

            JsonArray rooms = new JsonArray();
            JsonObject room = new JsonObject();
            room.addProperty("adults", 1);
            rooms.add(room);
            body.add("rooms", rooms);

            body.addProperty("resultsSize", maxDesired);
            body.addProperty("sort", "RECOMMENDED");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://hotels4.p.rapidapi.com/properties/v2/list"))
                    .header("Content-Type", "application/json")
                    .header("X-RapidAPI-Key", RAPIDAPI_KEY)
                    .header("X-RapidAPI-Host", RAPIDAPI_HOST)
                    .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();

            JsonArray properties = root.getAsJsonObject("data")
                    .getAsJsonObject("propertySearch")
                    .getAsJsonArray("properties");

            for (JsonElement el : properties) {
                JsonObject hotel = el.getAsJsonObject();
                JsonObject result = new JsonObject();

                result.addProperty("hotelName", hotel.get("name").getAsString());

                JsonObject price = hotel.getAsJsonObject("price").getAsJsonObject("lead");
                result.addProperty("lowestRoomRate", price.get("amount").getAsDouble());

                JsonObject distance = hotel.getAsJsonObject("destinationInfo").getAsJsonObject("distanceFromDestination");
                result.addProperty("distanceFromAirport", distance.get("value").getAsDouble());

                result.addProperty("checkInDate", checkInDate);
                result.addProperty("checkOutDate", checkOutDate);

                // Lookup geolocation
                String addressQuery = hotel.get("name").getAsString() + ", " + city;
                JsonObject geo = getGeoLocation(addressQuery);
                if (geo != null) {
                    result.addProperty("formattedAddress", geo.get("formattedAddress").getAsString());
                    result.addProperty("latitude", geo.get("lat").getAsDouble());
                    result.addProperty("longitude", geo.get("lng").getAsDouble());
                }

                hotels.add(result);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return hotels;
    }

    private JsonObject getGeoLocation(String query) {
        try {
            String url = "https://api.opencagedata.com/geocode/v1/json?q=" +
                    URLEncoder.encode(query, StandardCharsets.UTF_8) +
                    "&key=" + GEOCODE_API_KEY;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray results = root.getAsJsonArray("results");

            if (results != null && results.size() > 0) {
                JsonObject geo = new JsonObject();
                JsonObject first = results.get(0).getAsJsonObject();
                JsonObject geometry = first.getAsJsonObject("geometry");

                geo.addProperty("lat", geometry.get("lat").getAsDouble());
                geo.addProperty("lng", geometry.get("lng").getAsDouble());
                geo.addProperty("formattedAddress", first.get("formatted").getAsString());

                return geo;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private JsonObject parseDateToJson(String dateStr) {
        String[] parts = dateStr.split("-");
        JsonObject obj = new JsonObject();
        obj.addProperty("year", Integer.parseInt(parts[0]));
        obj.addProperty("month", Integer.parseInt(parts[1]));
        obj.addProperty("day", Integer.parseInt(parts[2]));
        return obj;
    }
}
