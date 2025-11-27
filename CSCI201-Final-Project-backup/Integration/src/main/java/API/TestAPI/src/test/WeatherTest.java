package API.TestAPI.src.test;

import weatherAPI.*;
import java.time.*;

public class WeatherTest {
    public static void main(String[] args) {
        WeatherAPI api = new OpenWeatherAPI();
        String city = "Shanghai";
        LocalDate today = LocalDate.now();

        WeatherData data = api.getWeather(city, today);

        System.out.println("Weather in " + city + ":");
        System.out.println(data);
    }
}