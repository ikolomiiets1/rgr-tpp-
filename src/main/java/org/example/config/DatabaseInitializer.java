package org.example.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.example.entity.Train;
import org.example.entity.User;
import org.example.repository.TrainRepository;
import org.example.repository.UserRepository;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Base64;

@Component
@RequiredArgsConstructor
@Order(1)
public class DatabaseInitializer {
    private final JdbcTemplate jdbcTemplate;
    private final UserRepository userRepository;
    private final TrainRepository trainRepository;

    @PostConstruct
    public void init() {
        if (!isDatabaseInitialized()){
            initializedDatabase();
            markDatabaseAsInitialized();
        }
    }

    private boolean isDatabaseInitialized(){
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'db_initalized'";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            if (count == null || count == 0){
                return false;
            }

            sql = "SELECT COUNT(*) FROM db_initialized";
            count = jdbcTemplate.queryForObject(sql, Integer.class);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private void markDatabaseAsInitialized(){
        try{
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS db_initialized (id INTEGER PRIMARY KEY, initialized BOOLEAN)");
            jdbcTemplate.execute("INSERT INTO db_initialized (id, initialized) VALUES (1, true)");
        } catch (Exception e) {
        }
    }

    private void initializedDatabase(){
        createUsers();
        createInitialTrains();
    }

    private void createUsers(){
        if (userRepository.count() == 0) {
            String adminPassword = Base64.getEncoder().encodeToString("admin".getBytes());
            String userPassword = Base64.getEncoder().encodeToString("user".getBytes());

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(adminPassword);
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);

            User user = new User();
            user.setUsername("user");
            user.setPassword(userPassword);
            user.setRole(User.Role.USER);
            userRepository.save(user);
        }
    }

    private void createInitialTrains(){
        if (trainRepository.count() == 0) {
            Train train1 = new Train();
            train1.setTrainNumber("701");
            train1.setDepartureStation("Київ");
            train1.setArrivalStation("Львів");
            train1.setDepartureTime(LocalDateTime.now().plusDays(1).withHour(8).withMinute(0));
            train1.setArrivalTime(LocalDateTime.now().plusDays(1).withHour(14).withMinute(30));
            train1.setTotalSeats(200);
            train1.setAvailableSeats(150);
            trainRepository.save(train1);

            Train train2 = new Train();
            train2.setTrainNumber("702");
            train2.setDepartureStation("Львів");
            train2.setArrivalStation("Київ");
            train2.setDepartureTime(LocalDateTime.now().plusDays(1).withHour(16).withMinute(0));
            train2.setArrivalTime(LocalDateTime.now().plusDays(1).withHour(22).withMinute(30));
            train2.setTotalSeats(200);
            train2.setAvailableSeats(180);
            trainRepository.save(train2);

            Train train3 = new Train();
            train3.setTrainNumber("801");
            train3.setDepartureStation("Київ");
            train3.setArrivalStation("Одеса");
            train3.setDepartureTime(LocalDateTime.now().plusDays(2).withHour(9).withMinute(30));
            train3.setArrivalTime(LocalDateTime.now().plusDays(2).withHour(16).withMinute(45));
            train3.setTotalSeats(150);
            train3.setAvailableSeats(120);
            trainRepository.save(train3);
        }
    }
}
