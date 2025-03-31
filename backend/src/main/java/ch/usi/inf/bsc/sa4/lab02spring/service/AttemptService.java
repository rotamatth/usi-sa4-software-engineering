package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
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

    @Autowired
    public AttemptService(AttemptRepository attemptRepository, ExerciseRepository exerciseRepository) {
        this.attemptRepository = attemptRepository;
        this.exerciseRepository = exerciseRepository;
    }

    /**
     * Creates a new attempt and persists it in the DB.
     *
     * @param createAttemptDTO the data to create a new user.
     * @return the newly created user.
     * @spec.requires <code>createUserDTO != null</code>
     */
    public Attempt createAttempt(CreateAttemptDTO createAttemptDTO) {
        Optional<Exercise> exerciseOpt = exerciseRepository.findById(createAttemptDTO.exerciseid());
        if (exerciseOpt.isEmpty()) {
            throw new IllegalArgumentException("Exercise not found");
        }
        Exercise exercise = exerciseOpt.get();
        Attempt newAttempt = new Attempt(createAttemptDTO.userid(), createAttemptDTO.exerciseid(), createAttemptDTO.answers());

        Boolean isCorrect = exercise.checkAttempt(newAttempt);
        newAttempt.setStatus(isCorrect ? "solved" : "failed");
        return this.attemptRepository.save(newAttempt);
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
