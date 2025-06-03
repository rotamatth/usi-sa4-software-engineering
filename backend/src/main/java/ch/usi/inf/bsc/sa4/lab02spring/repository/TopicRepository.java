package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.Topic;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

/** Repository interface for performing CRUD operations on Topic documents in MongoDB. */
@Repository
public interface TopicRepository extends MongoRepository<Topic, String> {

  /**
   * Finds a topic by its ID and includes associated items via MongoDB DBRef resolution.
   *
   * @param topicId the ID of the topic
   * @return an Optional containing the topic if found, otherwise empty
   */
  @Query("{ '_id': ?0 }")
  Optional<Topic> findTopicWithItems(String topicId);

  /**
   * Performs a case-insensitive search for topics by name. The search returns all topics whose
   * names contain the specified text, regardless of case.
   *
   * @param name the text to search for in the topic names
   * @return list of matching topics, or an empty list if no matches are found
   */
  List<Topic> findByNameContainingIgnoreCase(String name);
}
