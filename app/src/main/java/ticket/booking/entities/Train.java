package ticket.booking.entities;
import com.fasterxml.jackson.annotation.JsonProperty;


import java.util.List;
import java.util.Map;
import java.util.Date;

public class Train {
    private String trainId;
    private String trainName;
    private String trainNumber;
    private String Source;
    private String Destination;
    private Date time;
    private List<List<Integer>> seats; //this is how you store in 2-D list
    private Map<String,String> stationTime;
    private List<String> stations;

    public static final int SEAT_FREE = 0;
    public static final int SEAT_BOOKED = 1;
    public Train(String trainId, String trainName, String trainNumber,String Source,String Destination, List<List<Integer>> seats, Map<String,String> stationTime, List<String> stations) {
        this.trainId = trainId;
        this.trainName = trainName;
        this.trainNumber = trainNumber;
        this.Source = Source;
        this.Destination = Destination;
        this.seats = seats;
        this.time = time;
        this.stationTime = stationTime;
        this.stations = stations;
    }

    public Train() {

    }

    public String getTrainId() {
        return trainId;
    }
    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }
    public String getTrainName() {
        return trainName;
    }
    public void setTrainName(String trainName) {
        this.trainName = trainName;
    }
    public String getTrainNumber() {
        return trainNumber;
    }
    public void setTrainNumber(String trainNumber) {
        this.trainNumber = trainNumber;
    }
    public String getSource() {
        return Source;
    }
    public void setSource(String source) {
        Source = source;
    }
    public String getDestination() {
        return Destination;
    }
    public void setDestination(String destination) {
        Destination = destination;
    }
    public Date getTime() {
        return time;
    }
    public void setTime(Date time) {
        this.time = time;
    }
    public List<List<Integer>> getSeats() {
        return seats;
    }
    public void setSeats(List<List<Integer>> seats) {
        this.seats = seats;
    }
    public Map<String, String> getStationTime() {
        return stationTime;
    }
    public void setStationTime(Map<String, String> stationTime) {
        this.stationTime = stationTime;
    }
    public List<String> getStations() {
        return stations;
    }
    public void setStations(List<String> stations) {
        this.stations = stations;
    }

    public String getTrainInfo(){
        return String.format("Train ID:%s Train NUMBER:%s", trainId, trainNumber);
    }

}
