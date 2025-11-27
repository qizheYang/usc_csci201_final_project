package API.HotelAPI.src.hotelAPI;

import java.util.List;

public class HotelTest {
    public static void main(String[] args) {
        HotelAPI api = new RapidAPI();

        String city = "Shanghai";
        String checkInDate = "2025-04-20";
        String checkOutDate = "2025-04-22";

        List<HotelData> hotels = api.getHotels(city, checkInDate, checkOutDate);

        if (hotels.isEmpty()) {
            System.out.println("No hotels found for " + city);
        } else {
            System.out.println("Hotels found in " + city + ":");
            for (HotelData hotel : hotels) {
                System.out.println("-----------------------------");
                System.out.println(hotel);
            }
        }
    }
}
