package ch.usi.inf.bsc.sa4.lab02spring.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;

public interface MaterialRepository extends MongoRepository<Material, String> {
}
