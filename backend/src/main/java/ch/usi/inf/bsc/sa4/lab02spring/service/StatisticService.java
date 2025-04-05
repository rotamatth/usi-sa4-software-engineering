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
    public StatisticService(ExerciseService exerciseService, UserService userService, AttemptService attemptService, UserRepository userRepository) {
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

            //Number of total attempts
            int totalAttempts = attemptService.getByUserId(userObject.getId()).size();

            //Number correct Exercises
            int correctExercises = exerciseService.getCompletedExercise(userObject.getId()).size();

            int incorrectExercises = totalAttempts - correctExercises;//TODO: I'm assuming all the remaining attempts are NOT correct  (this has to be improved later on)

            // int correctExercises = exerciseService.getCorrectExercises(userObject.getId()); // TODO: remove comment once the getCorrectExercises method has been implemented
            // int wrongExercises = exerciseService.getWrongExercises(userObject.getId()); // TODO: remove comment once the getWrongExercises method has been implemented ( I will implement both methods, I just need additional methods in Exercise and Attempts)

            int totalExercisesAssigned = exerciseService.getAllExercises().size(); // TODO: this is a temporary solution, we need to get the exercises assigned to the user

            double completionRate = totalExercisesAssigned > 0
                    ?
                    (double) correctExercises / totalExercisesAssigned * 100
                    :
                    0f;

            /* // For testing purposes
            int correctExercises = 2;
            int wrongExercises = 4;
            */

            userObject.updateStats(old_stats.newStats(
                    totalAttempts,
                    correctExercises,
                    incorrectExercises,
                    totalExercisesAssigned,
                    completionRate
            ));
            this.userRepository.save(userObject);
            return userObject;
        }
        return null;

    }

}
