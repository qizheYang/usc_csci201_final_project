package main;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

@WebServlet("/api/weather")
public class WeatherServlet extends HttpServlet {

    private static final String API_KEY = "9ad163a00f70fb040a97016d7d0bc042";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String location = request.getParameter("location");

        if (location == null || location.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("Missing or empty parameter: location");
            return;
        }

        try {
            String encodedLocation = URLEncoder.encode(location, StandardCharsets.UTF_8);
            String url = "https://api.openweathermap.org/data/2.5/weather?q=" +
                    encodedLocation + "&appid=" + API_KEY + "&units=metric";

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .build();

            HttpResponse<String> httpResponse = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            String responseBody = httpResponse.body();

            JsonObject root = JsonParser.parseString(responseBody).getAsJsonObject();

            if (root.has("cod") && root.get("cod").getAsInt() != 200) {
                String message = root.has("message") ? root.get("message").getAsString() : "Error fetching weather data";
                response.setStatus(httpResponse.statusCode());
                response.getWriter().write(message);
                return;
            }

            double temp = root.getAsJsonObject("main").get("temp").getAsDouble();
            String condition = root.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString();
            String icon = root.getAsJsonArray("weather").get(0).getAsJsonObject().get("icon").getAsString();
            String iconUrl = "https://openweathermap.org/img/wn/" + icon + "@2x.png";

            String jsonResponse = String.format(
                    "{\"temperature\":%.2f,\"condition\":\"%s\",\"iconUrl\":\"%s\"}",
                    temp, condition, iconUrl
            );

            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(jsonResponse);

        } catch (IOException | InterruptedException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("Internal server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
