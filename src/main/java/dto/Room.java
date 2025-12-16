package dto;

public class Room {
    private String roomCode;
    private String roomDescription;
    private String[] ratePlans;

    public Room(String roomCode, String roomDescription, String[] ratePlans) {
        this.roomCode = roomCode;
        this.roomDescription = roomDescription;
        this.ratePlans = ratePlans;
    }
}
