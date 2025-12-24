package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.entity.Train;
import org.example.repository.TrainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TrainService {
    private final TrainRepository trainRepository;

    public List<Train> getAllTrains(){
        return trainRepository.findAll();
    }

    public Optional<Train> getTrainById(Long id){
        return trainRepository.findById(id);
    }

    @Transactional
    public Train saveTrain(Train train){
        return trainRepository.save(train);
    }

    @Transactional
    public void deleteTrain(Long id){
        trainRepository.deleteById(id);
    }

    @Transactional
    public Train updateTrain(Long id, Train trainDetails){
        Train train = trainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Потяг не знайдено з ID: " + id));

        train.setTrainNumber(trainDetails.getTrainNumber());
        train.setDepartureStation(trainDetails.getDepartureStation());
        train.setArrivalStation(trainDetails.getArrivalStation());
        train.setDepartureTime(trainDetails.getDepartureTime());
        train.setArrivalTime(trainDetails.getArrivalTime());

        return trainRepository.save(train);
    }
}
