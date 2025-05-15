package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.QuestionSlots;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface QuestionSlotRepository extends MongoRepository<QuestionSlots, String> { }