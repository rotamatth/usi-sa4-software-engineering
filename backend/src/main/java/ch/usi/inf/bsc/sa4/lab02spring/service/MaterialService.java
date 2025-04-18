package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MaterialService {
  private final MaterialRepository materialRepository;
  private final GridFsTemplate gridFsTemplate;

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
      String title = createMaterialDTO.getTitle();
      String description = createMaterialDTO.getDescription();

      Material newMaterial;

      // Check for valid URL
      if (createMaterialDTO.getUrl() != null && !createMaterialDTO.getUrl().isEmpty() && !"null".equals(createMaterialDTO.getUrl())) {
        newMaterial = new URLMaterial(title, description, createMaterialDTO.getUrl());
      }
      // Check for file upload
      else if (createMaterialDTO.getFile() != null && !createMaterialDTO.getFile().isEmpty()) {
        MultipartFile file = createMaterialDTO.getFile();
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();
        long fileSize = file.getSize();

        // Store file in GridFS
        ObjectId fileId = gridFsTemplate.store(
                file.getInputStream(),
                filename,
                contentType
        );

        if ("application/pdf".equals(contentType)) {
          newMaterial = new PDFMaterial(title, description, fileId.toString(), filename, fileSize);
        } else if ("text/markdown".equals(contentType)) {
          newMaterial = new MDMaterial(title, description, fileId.toString(), filename);
        } else {
          throw new IllegalArgumentException("Unsupported file type: " + contentType);
        }
      } else {
        throw new IllegalArgumentException("Both file and URL are missing or invalid.");
      }

      return Optional.of(this.materialRepository.save(newMaterial));
    } catch (Exception e) {
      e.printStackTrace();  // Log exception to understand the issue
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
    Optional<Material> optMaterial = materialRepository.findById(id);
    if (optMaterial.isPresent()) {
      Material material = optMaterial.get();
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
