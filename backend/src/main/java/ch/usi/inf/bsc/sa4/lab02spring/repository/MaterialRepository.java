package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Repository interface for performing CRUD operations on Material documents in MongoDB.
 * Inherits basic methods like save, findById, delete, and findAll.
 */
public interface MaterialRepository extends MongoRepository<Material, String> {}
