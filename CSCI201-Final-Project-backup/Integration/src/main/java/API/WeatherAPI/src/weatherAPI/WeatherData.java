package API.WeatherAPI.src.weatherAPI;

public class WeatherData {
    private double temperature;
    private String condition;

    // Constructor
    public WeatherData(double temperature, String condition, String iconUrl) {
        this.temperature = temperature;
        this.condition = condition;
    }

    // Getters
    public double getTemperature() {
        return temperature;
    }
    public String getCondition() {
        return condition;
    }

    // Printer
    public String toString() {
        return "Temperature: " + temperature + "C \nCondition: " + condition;
    }
}
