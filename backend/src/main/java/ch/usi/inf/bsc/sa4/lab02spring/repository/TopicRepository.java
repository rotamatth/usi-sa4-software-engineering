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

  List<Topic> findByNameContainingIgnoreCase(String name);
}
