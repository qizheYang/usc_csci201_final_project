package API.HotelAPI.src.hotelAPI;

public class GeoLocation {
    private double latitude;
    private double longitude;
    private String formattedAddress;

    public GeoLocation(double latitude, double longitude, String formattedAddress) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.formattedAddress = formattedAddress;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getFormattedAddress() {
        return formattedAddress;
    }

    @Override
    public String toString() {
        return formattedAddress + " (" + latitude + ", " + longitude + ")";
    }
}
