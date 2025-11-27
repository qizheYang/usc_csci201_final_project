package API.HotelAPI.src.hotelAPI;

import com.google.gson.*;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RapidAPI implements HotelAPI {
	// This one costs $1/month LMAO
    private static final String API_KEY = "acd0f7a125msh39daf31dedd6bfep1f598fjsn4c1c5c108782";
    private static final String API_HOST = "hotels4.p.rapidapi.com";
    private static final Gson gson = new Gson();

    private final GeoAPI geoAPI = new OpenCageGeoAPI();

    @Override
    public List<HotelData> getHotels(String city, String checkInDate, String checkOutDate) {
        List<HotelData> hotelList = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        try {
            String destinationId = getDestinationId(city);
            if (destinationId == null) {
                System.err.println("Destination ID not found for city: " + city);
                return hotelList;
            }

            // int fetched = 0;
            int startIndex = 0;
            int batchSize = 10;
            int maxDesired = 10;

            while (hotelList.size() < maxDesired) {
                // Build request body
                JsonObject requestBody = new JsonObject();
                requestBody.addProperty("currency", "USD");
                requestBody.addProperty("locale", "en_US");

                JsonObject destination = new JsonObject();
                destination.addProperty("regionId", destinationId);
                requestBody.add("destination", destination);

                String[] checkInParts = checkInDate.split("-");
                String[] checkOutParts = checkOutDate.split("-");

                JsonObject checkIn = new JsonObject();
                checkIn.addProperty("day", Integer.parseInt(checkInParts[2]));
                checkIn.addProperty("month", Integer.parseInt(checkInParts[1]));
                checkIn.addProperty("year", Integer.parseInt(checkInParts[0]));
                requestBody.add("checkInDate", checkIn);

                JsonObject checkOut = new JsonObject();
                checkOut.addProperty("day", Integer.parseInt(checkOutParts[2]));
                checkOut.addProperty("month", Integer.parseInt(checkOutParts[1]));
                checkOut.addProperty("year", Integer.parseInt(checkOutParts[0]));
                requestBody.add("checkOutDate", checkOut);

                JsonArray rooms = new JsonArray();
                JsonObject room = new JsonObject();
                room.addProperty("adults", 1);
                rooms.add(room);
                requestBody.add("rooms", rooms);

                requestBody.addProperty("resultsStartingIndex", startIndex);
                requestBody.addProperty("resultsSize", batchSize);
                requestBody.addProperty("sort", "RECOMMENDED");

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("https://hotels4.p.rapidapi.com/properties/v2/list"))
                        .header("Content-Type", "application/json")
                        .header("X-RapidAPI-Key", API_KEY)
                        .header("X-RapidAPI-Host", API_HOST)
                        .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(requestBody)))
                        .build();

                HttpClient client = HttpClient.newHttpClient();
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                JsonObject responseJson = JsonParser.parseString(response.body()).getAsJsonObject();
                JsonArray properties = responseJson.getAsJsonObject("data")
                        .getAsJsonObject("propertySearch")
                        .getAsJsonArray("properties");

                if (properties.size() == 0) break; // no more hotels to fetch

                for (JsonElement element : properties) {
                    JsonObject hotel = element.getAsJsonObject();

                    String hotelName = hotel.get("name").getAsString();
                    double lowestRoomRate = hotel.getAsJsonObject("price")
                            .get("lead").getAsJsonObject()
                            .get("amount").getAsDouble();
                    double distanceFromAirport = hotel.getAsJsonObject("destinationInfo")
                            .getAsJsonObject("distanceFromDestination")
                            .get("value").getAsDouble();

                    String addressQuery = hotelName + ", " + city;
                    if (hotel.has("address") && hotel.get("address").isJsonObject()) {
                        JsonObject a = hotel.getAsJsonObject("address");
                        if (a.has("streetAddress") && !a.get("streetAddress").isJsonNull())
                            addressQuery = hotelName + ", " + a.get("streetAddress").getAsString() + ", " + city;
                        if (a.has("postalCode") && !a.get("postalCode").isJsonNull())
                            addressQuery += ", " + a.get("postalCode").getAsString();
                    }

                    GeoLocation geo = geoAPI.getGeoLocation(addressQuery);
                    if (geo == null || geo.getFormattedAddress() == null) continue;

                    String formatted = geo.getFormattedAddress().toLowerCase().replace(" ", "");
                    String cityMatch = city.toLowerCase().replace(" ", "");
                    if (!formatted.contains(cityMatch)) continue;

                    double lat = geo.getLatitude();
                    double lng = geo.getLongitude();
                    if (lat == 0.0 && lng == 0.0) continue;

                    String key = hotelName.toLowerCase().trim() + "|" + geo.getFormattedAddress().toLowerCase().trim();
                    if (seen.contains(key)) continue;
                    seen.add(key);

                    HotelData hotelData = new HotelData(
                            hotelName,
                            lowestRoomRate,
                            distanceFromAirport,
                            checkInDate,
                            checkOutDate,
                            lat,
                            lng,
                            geo.getFormattedAddress()
                    );

                    hotelList.add(hotelData);

                    if (hotelList.size() >= maxDesired) break;
                }

                startIndex += batchSize;
            }

        } catch (IOException | InterruptedException | JsonSyntaxException | IllegalStateException e) {
            e.printStackTrace();
        }

        return hotelList;
    }


    private String getDestinationId(String city) throws IOException, InterruptedException {
        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String url = "https://hotels4.p.rapidapi.com/locations/v3/search?q=" + encodedCity + "&locale=en_US";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("X-RapidAPI-Key", API_KEY)
                .header("X-RapidAPI-Host", API_HOST)
                .GET()
                .build();

        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JsonObject responseJson = JsonParser.parseString(response.body()).getAsJsonObject();
        JsonArray suggestions = responseJson.getAsJsonArray("sr");

        if (suggestions.size() > 0) {
            return suggestions.get(0).getAsJsonObject().get("gaiaId").getAsString();
        }

        return null;
    }
}
