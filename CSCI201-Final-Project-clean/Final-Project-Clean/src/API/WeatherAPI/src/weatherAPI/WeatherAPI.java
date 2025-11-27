package API.WeatherAPI.src.weatherAPI;

import java.time.LocalDate;

public interface WeatherAPI {
    WeatherData getWeather(String location, LocalDate date);
}
