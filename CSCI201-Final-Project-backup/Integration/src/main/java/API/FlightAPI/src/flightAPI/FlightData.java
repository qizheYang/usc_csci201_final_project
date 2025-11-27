package API.FlightAPI.src.flightAPI;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FlightData {
    private String airline;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String duration;
    private int stops;
    private double price;
    private String currencyCode;
    private String flightNumber;
    private List<FlightLeg> legs = new ArrayList<>();

    public FlightData(String airline, LocalDateTime departureTime, LocalDateTime arrivalTime,
                      String duration, int stops, double price, String currencyCode,
                      String flightNumber) {
        this.airline = airline;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.duration = duration;
        this.stops = stops;
        this.price = price;
        this.currencyCode = currencyCode;
        this.flightNumber = flightNumber;
    }

    // Getters
    public String getAirline() { return airline; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public String getDuration() { return duration; }
    public int getStops() { return stops; }
    public double getPrice() { return price; }
    public String getCurrencyCode() { return currencyCode; }
    public String getFlightNumber() { return flightNumber; }
    public List<FlightLeg> getLegs() { return legs; }

    // Setters
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public void setPrice(double price) { this.price = price; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }

    public void addLeg(FlightLeg leg) {
        legs.add(leg);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Airline: ").append(airline).append("\n");
        sb.append("Departure: ").append(departureTime).append("\n");
        sb.append("Arrival: ").append(arrivalTime).append("\n");
        sb.append("Duration: ").append(duration).append("\n");
        sb.append("Stops: ").append(stops).append("\n");
        sb.append("Flight Number: ").append(flightNumber).append("\n");
        sb.append("Price: ").append(currencyCode).append(" ").append(price).append("\n");

        if (!legs.isEmpty()) {
            sb.append("Legs:\n");
            for (FlightLeg leg : legs) {
                sb.append("  → ").append(leg).append("\n");
            }
        }

        return sb.toString();
    }
}
