package API.HotelAPI.src.hotelAPI;

public class HotelData {
    private String hotelName;
    private double lowestRoomRate;
    private double distanceFromAirport;
    private String checkInDate;
    private String checkOutDate;
    private double latitude;
    private double longitude;
    private String formattedAddress;

    public HotelData(String hotelName, double lowestRoomRate, double distanceFromAirport,
                     String checkInDate, String checkOutDate,
                     double latitude, double longitude, String formattedAddress) {
        this.hotelName = hotelName;
        this.lowestRoomRate = lowestRoomRate;
        this.distanceFromAirport = distanceFromAirport;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.latitude = latitude;
        this.longitude = longitude;
        this.formattedAddress = formattedAddress;
    }

    public String getHotelName() { return hotelName; }
    public double getLowestRoomRate() { return lowestRoomRate; }
    public double getDistanceFromAirport() { return distanceFromAirport; }
    public String getCheckInDate() { return checkInDate; }
    public String getCheckOutDate() { return checkOutDate; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getFormattedAddress() { return formattedAddress; }

    @Override
    public String toString() {
        return "Hotel Name: " + hotelName +
               "\nLowest Room Rate: $" + lowestRoomRate +
               "\nDistance from Airport: " + distanceFromAirport + " km" +
               "\nCheck-In Date: " + checkInDate +
               "\nCheck-Out Date: " + checkOutDate +
               "\nAddress: " + formattedAddress +
               "\nLatitude: " + latitude +
               "\nLongitude: " + longitude;
    }
}
