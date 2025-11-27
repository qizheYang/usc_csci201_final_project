package API.HotelAPI.src.hotelAPI;

import com.google.gson.*;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class OpenCageGeoAPI implements GeoAPI {
	// API from Charles
    private static final String API_KEY = "c89f096c6efb45f6a70007253746d7b2";

    @Override
    public GeoLocation getGeoLocation(String query) {
        try {
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String url = "https://api.opencagedata.com/geocode/v1/json?q=" + encodedQuery + "&key=" + API_KEY;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();
            JsonArray results = root.getAsJsonArray("results");

            if (results == null || results.size() == 0) {
                return null;
            }

            JsonObject firstResult = results.get(0).getAsJsonObject();
            JsonObject geometry = firstResult.getAsJsonObject("geometry");
            double lat = geometry.get("lat").getAsDouble();
            double lng = geometry.get("lng").getAsDouble();
            String formatted = firstResult.get("formatted").getAsString();

            return new GeoLocation(lat, lng, formatted);

        } catch (IOException | InterruptedException | JsonParseException e) {
            e.printStackTrace();
            return null;
        }
    }
}
