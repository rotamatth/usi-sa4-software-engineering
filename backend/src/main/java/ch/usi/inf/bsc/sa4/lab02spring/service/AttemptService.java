package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import java.util.List;
import java.util.Optional;

import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * A service class to support attempt management.
 */
@Service
public class AttemptService {
    private final AttemptRepository attemptRepository;

    @Autowired
    public AttemptService(AttemptRepository attemptRepository) {
        this.attemptRepository = attemptRepository;
    }

    /**
     * Creates a new attempt and persists it in the DB.
     *
     * @param createAttemptDTO the data to create a new user.
     * @return the newly created user.
     * @spec.requires <code>createUserDTO != null</code>
     */
    public Attempt createAttempt(CreateAttemptDTO createAttemptDTO) {
        Attempt newAttempt = new Attempt(createAttemptDTO.userid(), createAttemptDTO.exerciseid(), createAttemptDTO.content());
        return this.attemptRepository.save(newAttempt);
    }

    /**
     * Looks for an attempt by its id.
     *
     * @param attemptid
     * @return an optional which contains the user with the given id if it exists, otherwise an empty optional.
     * @spec.requires <code>userId != null</code>
     */
    public Optional<Attempt> getByAttemptId(String attemptid) {
        return attemptRepository.findById(attemptid);
    }

}
