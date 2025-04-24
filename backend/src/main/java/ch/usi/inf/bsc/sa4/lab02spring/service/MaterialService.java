package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * The MaterialService class provides business logic operations for Material entities. This class
 * handles all service layer operations related to materials, including: - Retrieving all materials
 * - Finding specific materials by ID - Creating new materials - Updating existing materials -
 * Deleting materials This class uses MaterialRepository to perform database operations.
 */
@Service
public class MaterialService {

  /** Logger for logging messages related to MaterialService operations. */
  private static final Logger LOGGER = LoggerFactory.getLogger(MaterialService.class);

  /**
   * The repository used to perform database operations on Material entities. This field is final to
   * ensure immutability after initialization.
   */
  private final MaterialRepository materialRepository;

  /**
   * Constructs a new MaterialService with the specified MaterialRepository. This constructor is
   * used for dependency injection of the repository.
   *
   * @param materialRepository the repository to be used for database operations
   */
  @Autowired
  public MaterialService(MaterialRepository materialRepository) {
    this.materialRepository = materialRepository;
  }

  /**
   * Returns all materials.
   *
   * @return a list of all materials
   */
  public List<Material> getAllMaterials() {
    return materialRepository.findAll();
  }

  /**
   * Looks for a material with the given id.
   *
   * @param id the ID of the material to retrieve
   * @return optional containing the material if found, empty otherwise
   */
  public Optional<Material> getMaterial(String id) {
    return materialRepository.findById(id);
  }

  /**
   * Creates a new material and persists it in the DB.
   *
   * @param createMaterialDTO the data to create a new material
   * @return the newly created material
   */
  public Optional<Material> createMaterial(CreateMaterialDTO createMaterialDTO) {
    try {
      final String title = createMaterialDTO.title();
      final String description = createMaterialDTO.description();
      final String content = createMaterialDTO.content();
      final Material newMaterial = new Material(title, description, content);
      return Optional.of(this.materialRepository.save(newMaterial));
    } catch (Exception e) {
      LOGGER.error("Failed to create material: {}", e.getMessage(), e);
      return Optional.empty();
    }
  }

  /**
   * Updates the specified material. Does not change anything with the DBRef.
   *
   * @param id the ID of the material to be updated
   * @param updateMaterialDTO full or partial UpdateMaterialDTO
   * @return Either the updated material if successful or empty if not
   */
  public Optional<Material> updateMaterial(String id, UpdateMaterialDTO updateMaterialDTO) {
    final Optional<Material> optMaterial = materialRepository.findById(id);
    if (optMaterial.isPresent()) {
      final Material material = optMaterial.get();
      if (updateMaterialDTO.title() != null) {
        material.setTitle(updateMaterialDTO.title());
      }
      if (updateMaterialDTO.description() != null) {
        material.setDescription(updateMaterialDTO.description());
      }
      if (updateMaterialDTO.content() != null) {
        material.setContent(updateMaterialDTO.content());
      }
      return Optional.of(this.materialRepository.save(material));
    }
    return Optional.empty();
  }

  /**
   * Deletes material from the database. Only the material collection for now, DBRefs need to be
   * handled separately.
   *
   * @param id the ID of the material to be deleted
   */
  public void deleteMaterial(String id) {
    this.materialRepository.deleteById(id);
  }
}
