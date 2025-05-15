// AIAttemptResponseRepository.java
package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface AIAttemptResponseRepository extends MongoRepository<AIAttemptResponse, String> {
    List<AIAttemptResponse> findByVariantQuestionIdAndErrorSignatureAndIsPublicTrue(
            String variantQuestionId,
            String errorSignature);
}