package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Repository interface for performing CRUD operations on Exercise documents in MongoDB. Inherits
 * basic methods like save, findById, delete, and findAll.
 */
public interface ExerciseRepository extends MongoRepository<Exercise, String> {

  /**
   * Performs a case-insensitive search for exercises by title or description. The search is
   * performed on both title and description fields, returning exercises that contain the search
   * text in either field.
   *
   * @param title the text to search for in the title
   * @param description the text to search for in the description
   * @return list of matching exercises, or an empty list if no matches are found
   */
  List<Exercise> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
      String title, String description);
}
