package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for performing CRUD operations on User documents in MongoDB.
 * Includes custom query methods for user search and existence checks.
 */
@Repository
public interface UserRepository extends MongoRepository<User, String> {
  
  /**
   * Finds all users whose names contain the given substring (case-sensitive).
   *
   * @param name the substring to search in names
   * @return list of users whose names contain the substring
   */
  List<User> findByNameContaining(String name);

  /**
   * Finds a user by exact name match.
   *
   * @param name the exact name to search
   * @return an Optional containing the user if found
   */
  Optional<User> findByName(String name);

  /**
   * Checks if a user with the specified name exists.
   *
   * @param name the name to check
   * @return true if a user with that name exists, false otherwise
   */
  Boolean existsByName(String name);

  /**
   * Checks if a user with the specified email exists.
   *
   * @param email the email to check
   * @return true if a user with that email exists, false otherwise
   */
  Boolean existsByEmail(String email);

  /**
   * Finds a user by exact email match.
   *
   * @param email the exact email to search
   * @return an Optional containing the user if found
   */
  Optional<User> findByEmail(String email);
}
