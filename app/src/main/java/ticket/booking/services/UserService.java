package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ticket.booking.entities.Train.SEAT_BOOKED;
import static ticket.booking.entities.Train.SEAT_FREE;

public class UserService {
    private User user;
    private List<User> userList; //    importing jackson in build.gradle to use ObjectMapper for mapping of users_id to user_id
    private ObjectMapper objectMapper = new ObjectMapper();// using this file will read json data;
    private final String USERS_PATH = "app/src/main/resources/localDb/users.json";

    public UserService(User user1) throws IOException {
        System.out.println("Current working directory: " + new File(".").getAbsolutePath());
        this.user = user1;
        getUsers();
    }

    public UserService()throws IOException{
        System.out.println("Current working directory: " + new File(".").getAbsolutePath());
        getUsers();
    }

    public List<User> getUsers() throws IOException {
        File users = new File(USERS_PATH);     // this is how we read file;
        // mapping user_id => userId; using ObjectMapper to do that
        //using TypeRefrence as at runtime java can't read json file due to generics and to resolve this we have to use Typerefrence
        this.userList= objectMapper.readValue(users, new TypeReference<List<User>>() {});
        return this.userList;
    }

    public Boolean loginUser() {
        Optional<User> foundeUser = userList.stream().filter(user1 -> {
            return user1.getName().equalsIgnoreCase(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();
        return foundeUser.isPresent();
    }

    public Boolean signUp(User user1) {
        try {
            userList.add(user1);
            System.out.println("trying to save user"+ new File(USERS_PATH).getAbsolutePath());
            saveUserListToFile();
            System.out.println("saved Successfully");
            return Boolean.TRUE;
        } catch (IOException ex) {
            System.out.println("save failed"+ ex.getMessage());
            ex.printStackTrace();
            return Boolean.FALSE;
        }

    }

    private void saveUserListToFile() throws IOException {
        System.out.println("userList Size before saving"+ userList.size());
        for(User u : userList){
            System.out.println("UserName"+u.getName());
        }
        File userListFile = new File(USERS_PATH);
        objectMapper.writeValue(userListFile, userList);
    }

    public void fetchBooking() {
        user.printTicketsBooked();
    }

    public Boolean cancelBooking(String ticketId) {
        Optional<User> cancelTicket = userList.stream().filter(user1 -> user1.getTicketsBooked().stream().anyMatch(ticket -> ticket.getTicketId().equals(ticketId))).findFirst();
        if (cancelTicket.isEmpty()) {
            return Boolean.FALSE;
        }
        User foundUser = cancelTicket.get();

//        freening the cancelled seat
        Optional<Ticket> ticketToCancel = foundUser.getTicketsBooked().stream().filter(ticket -> ticket.getTicketId().equals(ticketId)).findFirst();

        if (ticketToCancel.isEmpty()) {
            System.out.println("Ticket not found");
            return Boolean.FALSE;
        }
        Ticket ticket = ticketToCancel.get();
        Train train = ticket.getTrain();
        int row = ticket.getSeatRow();
        int column = ticket.getSeatColumn();
        List<List<Integer>> seats = train.getSeats();
        seats.get(row).set(column,Train.SEAT_FREE);
        train.setSeats(seats);

        List<Ticket> tickets = foundUser.getTicketsBooked();
        tickets.removeIf(ticket1 -> ticket1.getTicketId().equals(ticketId));
        for(int i=0;i<userList.size();i++){
            if(userList.get(i).getUserId().equals(foundUser.getUserId())){
                userList.set(i,foundUser);
                break;
            }
        }
        try {
            saveUserListToFile();
            TrainService trainService = new TrainService();
            trainService.updateTrain(train);
            System.out.println("booking cancelled successfully");
            return Boolean.TRUE;
        } catch (IOException ex) {
            seats.get(row).set(column,Train.SEAT_BOOKED);
            foundUser.getTicketsBooked().add(ticket);
            System.out.println("cancellation failed");
            return Boolean.FALSE;
        }
    }

    public List<Train> getTrains(String Source, String Destination) {
        try{
            TrainService trainService = new TrainService();
            return trainService.searchTrains(Source, Destination);
        }
        catch(IOException ex){
            return new ArrayList<>();
        }
    }

//featching seats data
    public List<List<Integer>> fetchSeats(Train trainSelectedForBooking) {
        return trainSelectedForBooking.getSeats();
    }

//Booking seat for user
    public Boolean bookTrainSeat(Train trainSelectedForBooking, int row, int column) {
        if(user==null || trainSelectedForBooking==null) {
            return Boolean.FALSE;
        }
        List<List<Integer>> seats = trainSelectedForBooking.getSeats();

        if(seats==null){
            System.out.println("no seats available");
            return Boolean.FALSE;
        }
        if(row<0 || row>=seats.size()){
           System.out.println("invalid row");
           return Boolean.FALSE;
        }
        if(column<0 || column>=seats.get(row).size()){
           System.out.println("invalid column");
           return Boolean.FALSE;
        }
        if(seats.get(row).get(column)==SEAT_BOOKED){
          System.out.println("Seat already Booked");
          return Boolean.FALSE;
        }

        seats.get(row).set(column, SEAT_BOOKED);
        trainSelectedForBooking.setSeats(seats);


        String ticketId =UUID.randomUUID().toString();
        String newUser = this.user.getUserId();
        Ticket newTicket = new Ticket(ticketId,newUser,trainSelectedForBooking,row,column);
        this.user.getTicketsBooked().add(newTicket);

        for(int i=0;i<userList.size();i++){
            if(userList.get(i).getUserId().equals(newUser)){
                userList.set(i,this.user);
                break;
            }
        }
        try{
            saveUserListToFile();
            TrainService trainService = new TrainService();
            trainService.updateTrain(trainSelectedForBooking);
            System.out.println("booking successful! Your ticketId :"+ ticketId);
            return Boolean.TRUE;
        }
        catch(IOException ex){
            seats.get(row).set(column, Train.SEAT_FREE);
            this.user.getTicketsBooked().remove(newTicket);
            System.out.println("booking failed please try again");
            return Boolean.FALSE;
        }
    }


}
