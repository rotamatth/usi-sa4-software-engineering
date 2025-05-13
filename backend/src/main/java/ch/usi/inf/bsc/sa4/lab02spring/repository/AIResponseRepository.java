package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

/**
 * Repository interface for managing AI responses in the MongoDB database.
 *
 * <p>This interface extends the MongoRepository interface, providing CRUD operations and custom
 * query methods for AI responses.
 */
public interface AIResponseRepository extends MongoRepository<AIResponse, String> {
  /**
   * Finds a list of AIFileResponse objects by the specified file ID.
   *
   * @param fileId the ID of the file associated with the AI responses
   * @return a list of AIFileResponse objects matching the given file ID
   */
  @Query(
      "{'_class': 'ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse', 'fileId': ?0}")
  List<AIFileResponse> findByFileId(String fileId);

  /**
   * Finds a list of public AIFileResponse objects by the specified file ID.
   *
   * @param fileId the ID of the file associated with the AI responses
   * @return a list of public AIFileResponse objects matching the given file ID
   */
  @Query(
      "{'_class': 'ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse', 'fileId': ?0, 'published': true}")
  List<AIFileResponse> findByFileIdAndPublished(String fileId);

  /**
   * Finds a list of AIFileResponse objects by the specified file ID and user ID.
   *
   * @param fileId the ID of the file associated with the AI responses
   * @param ownerUserId the ID of the user associated with the AI responses
   * @return a list of AIFileResponse objects matching the given file ID and user ID
   */
  @Query(
      "{'_class': 'ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse', 'fileId': ?0, 'ownerUserId': ?1}")
  List<AIFileResponse> findByFileIdAndOwnerUserId(String fileId, String ownerUserId);

  /**
   * Finds all published AIAttemptResponse objects whose attemptId is in the given list. Using the
   * $in query lets us fetch all attempts in one round-trip
   *
   * @param attemptIds a list of attempt IDs to search for
   * @return a list of AIAttemptResponse objects matching the given attempt IDs
   */
  @Query(
      "{"
          + "'_class':'ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse',"
          + "'attemptId':{$in:?0},"
          + "'published':true"
          + "}")
  List<AIAttemptResponse> findByAttemptIdAndPublished(List<String> attemptIds);

  /**
   * Finds all AIAttemptResponse objects whose attemptId is in the given list and published status
   * matches the given value.
   *
   * @param attemptIds a list of attempt IDs to search for
   * @param published the published status to filter by
   * @return a list of AIAttemptResponse objects matching the given attempt IDs and published status
   */
  @Query(
      "{"
          + "'_class': 'ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse',"
          + "'attemptId': { $in: ?0 },"
          + "'published': ?1"
          + "}")
  List<AIAttemptResponse> findByAttemptIdAndPublishedStatus(
      List<String> attemptIds, boolean published);
}
