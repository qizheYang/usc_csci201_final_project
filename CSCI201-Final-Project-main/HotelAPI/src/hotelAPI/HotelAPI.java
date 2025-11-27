package hotelAPI;

import java.util.List;

public interface HotelAPI {
    List<HotelData> getHotels(String city, String checkInDate, String checkOutDate);
}
