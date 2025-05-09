package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AIResponseRepository extends MongoRepository<AIResponse, String> {}
