package API.WeatherAPI.src.weatherAPI;

import java.time.LocalDate;

public class WeatherTest {
    public static void main(String[] args) {
        WeatherAPI api = new OpenWeatherAPI();
        String name = "Tokyo";
        WeatherData data = api.getWeather(name, LocalDate.now());
        System.out.println(name);
        System.out.println(data);
    }
}