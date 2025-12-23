package api;

public class Room {
    private RoomType roomType;
    private int maxOccupancy;
    private Rate rate;

    // Getters
    public RoomType getRoomType() {
        return roomType;
    }

    public int getMaxOccupancy() {
        return maxOccupancy;
    }

    public Rate getRate() {
        return rate;
    }

    // Setters
    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public void setMaxOccupancy(int maxOccupancy) {
        this.maxOccupancy = maxOccupancy;
    }

    public void setRate(Rate rate) {
        this.rate = rate;
    }
}
