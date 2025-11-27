package API.TestAPI.src.test;

import hotelAPI.*;

import java.util.List;
import java.util.Scanner;

public class HotelTest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        HotelAPI api = new RapidAPI();

        System.out.print("Enter city name: ");
        String city = scanner.nextLine().trim();

        System.out.print("Enter check-in date (YYYY-MM-DD): ");
        String checkIn = scanner.nextLine().trim();

        System.out.print("Enter check-out date (YYYY-MM-DD): ");
        String checkOut = scanner.nextLine().trim();

        System.out.println("\nSearching hotels in " + city + " from " + checkIn + " to " + checkOut + "...\n");

        List<HotelData> hotels = api.getHotels(city, checkIn, checkOut);

        if (hotels == null || hotels.isEmpty()) {
            System.out.println("No hotels found.");
        } else {
            System.out.println("Hotels found in " + city + ":");
            for (HotelData hotel : hotels) {
                System.out.println("-----------------------------");
                System.out.println(hotel);
            }
        }

        scanner.close();
    }
}
