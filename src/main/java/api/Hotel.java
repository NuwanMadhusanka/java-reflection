package api;

public class Hotel extends Accommodation {
    private int starRating;
    private Room room;

    // Getters
    public int getStarRating() {
        return starRating;
    }

    public Room getRoom() {
        return room;
    }

    // Setters
    public void setStarRating(int starRating) {
        this.starRating = starRating;
    }

    public void setRoom(Room room) {
        this.room = room;
    }
}