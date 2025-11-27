package API.FlightAPI.src.flightAPI;

import java.time.LocalDateTime;

public class FlightLeg {
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private String flightNumber;
    private String marketingCarrier;
    private String operatingCarrier;

    public FlightLeg(String origin, String destination, LocalDateTime departureTime, LocalDateTime arrivalTime,
                     String flightNumber, String marketingCarrier, String operatingCarrier, String ignoredPlaneType) {
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.flightNumber = flightNumber;
        this.marketingCarrier = marketingCarrier;
        this.operatingCarrier = operatingCarrier;
    }

    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public String getFlightNumber() { return flightNumber; }
    public String getMarketingCarrier() { return marketingCarrier; }
    public String getOperatingCarrier() { return operatingCarrier; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(origin).append(" → ").append(destination).append(" | ");
        sb.append(marketingCarrier).append(flightNumber);
        if (operatingCarrier != null && !marketingCarrier.equals(operatingCarrier)) {
            sb.append(" (Operated by ").append(operatingCarrier).append(")");
        }
        sb.append(" | ").append(departureTime).append(" → ").append(arrivalTime);
        return sb.toString();
    }
}
