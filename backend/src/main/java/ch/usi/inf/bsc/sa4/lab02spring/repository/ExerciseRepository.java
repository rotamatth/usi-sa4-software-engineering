package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Repository interface for performing CRUD operations on Exercise documents in MongoDB. Inherits
 * basic methods like save, findById, delete, and findAll.
 */
public interface ExerciseRepository extends MongoRepository<Exercise, String> {

  List<Exercise> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
      String title, String description);
}
