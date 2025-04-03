package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
@Service
public class StatisticService {

    private UserRepository userRepository;
    private ExerciseRepository exerciseRepository;
    private AttemptRepository attemptRepository;

    private ExerciseService exerciseService;
    private UserService userService;
    private AttemptService attemptService;


    @Autowired
    private StatisticService(ExerciseService exerciseService, UserService userService, AttemptService attemptService, UserRepository userRepository) {
        this. userRepository = userRepository;
        this. exerciseService = exerciseService;
        this. userService = userService;
        this. attemptService = attemptService;
    }

    public User updateStatistics(String id){
        Optional<User> user = userService.getById(id);
        if (user.isPresent()) {
            User userObject = user.get();
            Statistics old_stats = userObject.getStats();
            int totalAttempts = attemptService.getByUserId(userObject.getId()).size();
            // int correctExercises = exerciseService.getCorrectExercises(userObject.getId()); // TODO: remove comment once the getCorrectExercises method has been implemented
            // int wrongExercises = exerciseService.getWrongExercises(userObject.getId()); // TODO: remove comment once the getWrongExercises method has been implemented ( I will implement both methods, I just need additional methods in Exercise and Attempts)

            int correctExercises = 2;
            int wrongExercises = 4;

            userObject.updateStats(old_stats.newStats(totalAttempts, correctExercises, wrongExercises));
            this.userRepository.save(userObject);


            return userObject;
        }
        return null;

    }

}
