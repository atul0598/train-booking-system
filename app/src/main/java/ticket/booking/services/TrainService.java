package ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ticket.booking.entities.Train;

import javax.swing.text.html.Option;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class TrainService {
    private final List<Train> trainList;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String Train_Path = "app/src/main/resources/localDb/trains.json";

    public TrainService() throws IOException {
        File trainsFile  = new File(Train_Path);
        trainList= objectMapper.readValue(trainsFile, new TypeReference<List<Train>>() {});
    }

    public List<Train> searchTrains(String source,String destination){
       return trainList.stream().filter(train ->{
           List<String> station = train.getStations();
           int sourceInd =  station.indexOf(source);
           int destinationInd = station.indexOf(destination);
           return sourceInd != -1 && destinationInd != -1 && sourceInd < destinationInd;
       }).toList();
    }
    private void saveTrainListToFile() throws IOException {
        File file = new File(Train_Path);
        objectMapper.writeValue(file, trainList);
    }

    public Boolean updateTrain(Train updateTrain){
        boolean found = false;
        for(int i=0;i<trainList.size();i++){
            if(trainList.get(i).getTrainId().equals(updateTrain.getTrainId())){
                trainList.set(i,updateTrain);
                found = true;
                break;
            }
        }
        if(!found){
            System.out.println("Train not found");
            return Boolean.FALSE;
        }
        try{
            saveTrainListToFile();
            return  Boolean.TRUE;
        }
        catch(IOException e){
            System.out.println("erroe saving train data");
            return Boolean.FALSE;
        }
    }

}
