package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractMaterial;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Repository interface for performing CRUD operations on Material documents in MongoDB. Inherits
 * basic methods like save, findById, delete, and findAll.
 */
public interface MaterialRepository extends MongoRepository<AbstractMaterial, String> {

  /**
   * Performs a case-insensitive search for materials by title or description. The search is
   * performed on both title and description fields, returning materials that contain the search
   * text in either field.
   *
   * @param title the text to search for in the title
   * @param description the text to search for in the description
   * @return list of matching materials, or an empty list if no matches are found
   */
  List<AbstractMaterial> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
      String title, String description);
}
