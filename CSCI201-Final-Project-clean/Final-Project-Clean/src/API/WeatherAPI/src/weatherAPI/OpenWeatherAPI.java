package API.WeatherAPI.src.weatherAPI;

import com.google.gson.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.LocalDate;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class OpenWeatherAPI implements WeatherAPI {
    // API from Charles Yang
    private static final String API_KEY = "9ad163a00f70fb040a97016d7d0bc042";
    @SuppressWarnings("unused")
	private static final Gson gson = new Gson();

    @Override
    public WeatherData getWeather(String location, LocalDate date) {
        try {
            String encodedLocation = URLEncoder.encode(location, StandardCharsets.UTF_8);
            String url = "https://api.openweathermap.org/data/2.5/weather?q=" +
                    encodedLocation + "&appid=" + API_KEY + "&units=metric";

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();

            if (root.has("cod") && !root.get("cod").getAsString().equals("200")) {
                return new WeatherData(0.0, "Unavailable", "");
            }

            double temp = root.getAsJsonObject("main").get("temp").getAsDouble();
            String condition = root.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString();
            String icon = root.getAsJsonArray("weather").get(0).getAsJsonObject().get("icon").getAsString();
            String iconUrl = "https://openweathermap.org/img/wn/" + icon + "@2x.png";

            return new WeatherData(temp, condition, iconUrl);

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return new WeatherData(0.0, "Unavailable", "");
        }
    }


}
