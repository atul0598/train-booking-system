package ticket.booking.entities;
import com.fasterxml.jackson.annotation.JsonProperty;



public class Ticket {
    private String ticketId;
    private String userId;
    private Train train;
    private int seatRow;
    private int seatColumn;

    public String getTicketInfo(){
        return String.format("Ticket ID: %s belongs to user %s from %s to %s on %s", ticketId, userId);
    }
    public Ticket(){

    }
    public Ticket(String ticketId, String userId,  Train train ,int seatRow, int seatColumn) {
        this.ticketId = ticketId;
        this.userId = userId;
        this.train = train;
        this.seatRow = seatRow;
        this.seatColumn = seatColumn;
    }

    public String getTicketId() {
        return ticketId;
    }
    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }
    public String getUserId() {
        return userId;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public Train getTrain() {
        return train;
    }
    public void setTrain(Train train) {
        this.train = train;
    }
    public int getSeatRow() {
        return seatRow;
    }
    public void setSeatRow(int seatRow) {
        this.seatRow = seatRow;
    }
    public int getSeatColumn() {
        return seatColumn;
    }
    public void setSeatColumn(int seatColumn) {
        this.seatColumn = seatColumn;
    }
}

