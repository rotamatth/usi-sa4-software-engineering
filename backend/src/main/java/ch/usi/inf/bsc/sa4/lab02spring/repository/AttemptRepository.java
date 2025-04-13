package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for performing CRUD operations on Attempt documents in MongoDB.
 */
@Repository
public interface AttemptRepository extends MongoRepository<Attempt, String> {

  /**
   * Finds all attempts by a user whose ID contains the given string.
   *
   * @param userid partial or full user ID
   * @return list of matching attempts
   */
  List<Attempt> findByUseridContaining(String userid);

  /**
   * Finds all attempts by a specific user for a specific exercise.
   *
   * @param userid the user's ID
   * @param exerciseid the exercise's ID
   * @return list of matching attempts
   */
  List<Attempt> findByUseridAndExerciseid(String userid, String exerciseid);

  /**
   * Finds all attempts for exercises whose ID contains the given string.
   *
   * @param exerciseid partial or full exercise ID
   * @return list of matching attempts
   */
  List<Attempt> findByExerciseidContaining(String exerciseid);
}
