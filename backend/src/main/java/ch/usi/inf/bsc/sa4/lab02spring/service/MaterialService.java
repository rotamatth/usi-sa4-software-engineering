package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service class for managing materials. Provides methods for creating, retrieving, updating, and
 * deleting materials, as well as handling file storage in GridFS.
 */
@Service
public class MaterialService {

  /** Logger for logging messages and errors. */
  private static final Logger LOGGER = LoggerFactory.getLogger(MaterialService.class);

  /** Name for conent type PDF */
  private static final String CONTENT_TYPE_PDF = "application/pdf";

  /** Name for content type Markdown */
  private static final String CONTENT_TYPE_MARKDOWN = "text/markdown";

  /** Name for content type URL */
  private static final String CONTENT_TYPE_URL = "url";

  /** The repository used to perform database operations on Material entities. */
  private final MaterialRepository materialRepository;

  /** Template for interacting with MongoDB GridFS for file storage. */
  private final GridFsTemplate gridFsTemplate;

  /**
   * Constructs a new MaterialService with the specified MaterialRepository. This constructor is
   * used for dependency injection of the repository.
   *
   * @param materialRepository the repository to be used for database operations
   * @param gridFsTemplate the template for interacting with GridFS
   */
  @Autowired
  public MaterialService(MaterialRepository materialRepository, GridFsTemplate gridFsTemplate) {
    this.materialRepository = materialRepository;
    this.gridFsTemplate = gridFsTemplate;
  }

  /**
   * Returns all materials.
   *
   * @return a list of all materials
   */
  public List<AbstractMaterial> getAllMaterials() {
    return materialRepository.findAll();
  }

  /**
   * Looks for a material with the given id.
   *
   * @param id the ID of the material to retrieve
   * @return optional containing the material if found, empty otherwise
   */
  public Optional<AbstractMaterial> getMaterial(String id) {
    return materialRepository.findById(id);
  }

  /**
   * Creates a new material and persists it in the DB.
   *
   * @param createMaterialDTO the data to create a new material
   * @return the newly created material
   */
  public Optional<AbstractMaterial> createMaterial(CreateMaterialDTO createMaterialDTO) {
    try {
      if (!createMaterialDTO.isValid()) {
        LOGGER.error("Invalid data for new material.");
        return Optional.empty();
      }

      final String title = createMaterialDTO.getTitle();
      final String description = createMaterialDTO.getDescription();
      AbstractMaterial newMaterial = null;

      if (createMaterialDTO.isUrlMaterial()) {
        newMaterial = new URLMaterial(title, description, createMaterialDTO.getUrl());
      } else if (createMaterialDTO.isFileMaterial()) {
        final MultipartFile file = createMaterialDTO.getFile();
        final String contentType = file.getContentType();
        final String filename = file.getOriginalFilename();
        final long fileSize = file.getSize();

        // Store file in GridFS
        final ObjectId fileId = gridFsTemplate.store(file.getInputStream(), filename, contentType);

        if (CONTENT_TYPE_PDF.equals(contentType)) {
          newMaterial = new PDFMaterial(title, description, fileId.toString(), filename, fileSize);
        } else if (CONTENT_TYPE_MARKDOWN.equals(contentType)) {
          newMaterial = new MDMaterial(title, description, fileId.toString(), filename);
        } else {
          throw new IllegalArgumentException("Unsupported file type: " + contentType);
        }
      } else {
        LOGGER.error("Invalid material type");
        throw new IllegalArgumentException("Material must be either URL or File type");
      }

      return Optional.of(materialRepository.save(newMaterial));

    } catch (Exception e) {
      LOGGER.error("Failed to create material: {}", e.getMessage(), e);
      return Optional.empty();
    }
  }

  /**
   * Updates the specified material. Does not change anything with the DBRef.
   *
   * @param id the ID of the material to be updated
   * @param dto full or partial UpdateMaterialDTO
   * @return Either the updated material if successful or empty if not
   */
  public Optional<AbstractMaterial> updateMaterial(String id, UpdateMaterialDTO dto) {
    final Optional<AbstractMaterial> optionalMaterial = materialRepository.findById(id);

    if (optionalMaterial.isPresent()) {
      if (dto.isValid()) {

        final String newTitle;
        final AbstractMaterial material = optionalMaterial.get();
        if (dto.getTitle() != null) {
          newTitle = dto.getTitle();
        } else {
          newTitle = material.getTitle();
        }

        final String newDescription;
        if (dto.getDescription() != null) {
          newDescription = dto.getDescription();
        } else {
          newDescription = material.getDescription();
        }

        try {
          final AbstractMaterial updatedMaterial =
              processUpdate(material, dto, newTitle, newDescription);
          return Optional.of(materialRepository.save(updatedMaterial));
        } catch (IOException e) {
          LOGGER.error("Failed to update material: {}", e.getMessage(), e);
          return Optional.empty();
        }

      } else {
        LOGGER.error("Invalid data for material update in the updateMaterialDTO");
      }
    }
    return Optional.empty();
  }

  /**
   * Processes the update of a material. This method handles the file upload and updates the title
   * and description. If a file is provided, it will replace the existing file in the database. If a
   * URL is provided, it will update the material to be a URLMaterial. If neither is provided, it
   * will only update the title and description.
   *
   * @param material the material to be updated
   * @param dto the DTO containing the new data
   * @param newTitle the new title for the material
   * @param newDescription the new description for the material
   * @return the updated material
   * @throws IOException if an error occurs while processing the file
   */
  private AbstractMaterial processUpdate(
      AbstractMaterial material, UpdateMaterialDTO dto, String newTitle, String newDescription)
      throws IOException {
    AbstractMaterial updatedMaterial = null;

    final MultipartFile file = dto.getFile();
    if (dto.hasValidFile()) {
      final String contentType = file.getContentType();
      deleteOldFile(material);

      final ObjectId fileId =
          gridFsTemplate.store(file.getInputStream(), file.getOriginalFilename(), contentType);

      updatedMaterial =
          createMaterialFromFile(
              material.getId(), newTitle, newDescription, fileId.toString(), file, contentType);
    } else if (CONTENT_TYPE_URL.equals(material.getContentType()) && dto.hasValidUrl()) {
      updatedMaterial = new URLMaterial(material.getId(), newTitle, newDescription, dto.getUrl());
    } else {
      material.setTitle(newTitle);
      material.setDescription(newDescription);
      updatedMaterial = material;
    }

    return updatedMaterial;
  }

  /**
   * Creates a new material from the provided file and other details.
   *
   * @param id the ID of the material
   * @param title the title of the material
   * @param description the description of the material
   * @param fileId the ID of the file in the database
   * @param file the file to be associated with the material
   * @param contentType the content type of the file
   * @return the created material
   * @throws IllegalArgumentException if the content type is not supported
   */
  private AbstractMaterial createMaterialFromFile(
      String id,
      String title,
      String description,
      String fileId,
      MultipartFile file,
      String contentType) {
    if (CONTENT_TYPE_PDF.equals(contentType)) {
      return new PDFMaterial(
          id, title, description, fileId, file.getOriginalFilename(), file.getSize());
    } else if (CONTENT_TYPE_MARKDOWN.equals(contentType)) {
      return new MDMaterial(id, title, description, fileId, file.getOriginalFilename());
    } else {
      throw new IllegalArgumentException("Unsupported file type: " + contentType);
    }
  }

  /**
   * Deletes the old file associated with the material. This is used when updating a material to
   * replace the old file with a new one.
   *
   * @param material the material whose old file is to be deleted
   */
  private void deleteOldFile(AbstractMaterial material) {
    try {
      material.deleteFile(gridFsTemplate);
    } catch (UnsupportedOperationException e) {
      LOGGER.warn("No file deletion required for material type: {}", material.getClass().getName());
      throw new IllegalStateException("File deletion not supported for this material type", e);
    }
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

  /**
   * Sets the topic ID for a material. This method updates the topic ID of the material with the
   * given ID and saves it to the database.
   *
   * @param id the ID of the material to update
   * @param topicId the new topic ID to set
   * @return an Optional containing the updated material if successful, or empty if not found
   */
  public Optional<AbstractMaterial> setTopicid(String id, String topicId) {
    final Optional<AbstractMaterial> optionalMaterial = materialRepository.findById(id);
    if (optionalMaterial.isPresent()) {
      final AbstractMaterial material = optionalMaterial.get();
      material.setTopicid(topicId);
      return Optional.of(materialRepository.save(material));
    } else {
      LOGGER.error("Material with ID {} not found", id);
      return Optional.empty();
    }
  }
}
