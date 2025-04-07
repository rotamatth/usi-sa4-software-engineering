package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateFeedbackDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * A service class to support attempt management.
 */
@Service
public class AttemptService {
    private final AttemptRepository attemptRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserService userService;

    @Autowired
    public AttemptService(AttemptRepository attemptRepository, ExerciseRepository exerciseRepository, UserService userService) {
        this.attemptRepository = attemptRepository;
        this.exerciseRepository = exerciseRepository;
        this.userService = userService;
    }

    /**
     * If createAttemptDTO data is valid, creates a new attempt and persists it in the DB.
     *
     * @param createAttemptDTO the data to create a new user.
     * @return optional with the newly created attempt if data was valid, empty optional otherwise.
     * @spec.requires <code>createUserDTO != null</code>
     */
    public Optional<Attempt> createAttempt(CreateAttemptDTO createAttemptDTO) {
        Optional<Exercise> exerciseOpt = exerciseRepository.findById(createAttemptDTO.exerciseid());
        Optional<User> userOpt = userService.getById(createAttemptDTO.userid());

        if (exerciseOpt.isPresent() && userOpt.isPresent() && exerciseOpt.get().isDraft()) {
            Exercise exercise = exerciseOpt.get();
            try {
                // creating the attempt might fail if the creation data is invalid for any answer within the attempt
                Attempt newAttempt = new Attempt(
                        createAttemptDTO.userid(),
                        createAttemptDTO.exerciseid(),
                        createAttemptDTO.answers()
                );
                if (exercise.isValidAttempt(newAttempt)) {
                    boolean status = exercise.checkAttempt(newAttempt);
                    newAttempt.setSuccessful(status);
                    return Optional.of(
                            this.attemptRepository.save(newAttempt)
                    );
                } else {
                    return Optional.empty();
                }
            } catch (Exception e) {
                return Optional.empty();
            }
        } else {
            return Optional.empty();
        }
    }

    public Optional<Attempt> createFeedback(String id, CreateFeedbackDTO createFeedbackDTO) {
        Optional<Attempt> attemptOpt = attemptRepository.findById(id);
        if (attemptOpt.isPresent()) {
            Attempt attempt = attemptOpt.get();
            try {
                attempt.setFeedback(createFeedbackDTO.feedback());
                return Optional.of(
                        this.attemptRepository.save(attempt)
                );
            } catch (Exception e) {
                return Optional.empty();
            }
        } else {
            return Optional.empty();
        }
    }

    /**
     * Looks for an attempt by its id.
     *
     * @param attemptid
     * @return an optional which contains the user with the given id if it exists, otherwise an empty optional.
     * @spec.requires <code>attemptId != null</code>
     */

    public Optional<Attempt> getByAttemptId(String attemptid) {
        return attemptRepository.findById(attemptid);
    }

    public List<Attempt> getAttemptsByExerciseId(String exerciseid) {
        return attemptRepository.findByExerciseidContaining(exerciseid);
    }


    public List<Attempt> getByUserId(String userid) {
        return attemptRepository.findByUseridContaining(userid);
    }

    /**
     * Returns all existing attempts.
     *
     * @return a list of all existing attempts.
     */
    public List<Attempt> getAllAttempts() {
        return this.attemptRepository.findAll();
    }
}
