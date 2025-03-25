package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ExerciseService {

    private ExerciseRepository exerciseRepository;

    @Autowired
    public ExerciseService(ExerciseRepository exerciseRepository) {
        this.exerciseRepository = exerciseRepository;
    }

    /**
     * Returns the exercise with the given id.
     *
     * @param id the id of the exercise to return.
     * @return an optional containing the exercise with the given id if it exists, an empty optional otherwise.
     */
    public Optional<Exercise> getExercise(String id) {
        return exerciseRepository.findById(id);
    }

    /**
     * Creates a new exercise and persists it in the DB.
     *
     * @return the newly created exercise.
     */
    public Exercise createEmptyExercise() {
        Exercise newExercise = new Exercise();
        newExercise = exerciseRepository.save(newExercise);
        return newExercise;
    }
}
