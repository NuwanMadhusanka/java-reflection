package dto;

public class Hotel {
    private String hotelName;
    private String hotelCode;
    private Room[] rooms;

    public Hotel(String hotelName, String hotelCode, Room[] rooms) {
        this.hotelName = hotelName;
        this.hotelCode = hotelCode;
        this.rooms = rooms;
    }
}
