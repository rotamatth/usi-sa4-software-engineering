package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;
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
  public Optional<Material> updateMaterial(String id, UpdateMaterialDTO dto) {
    Optional<Material> optionalMaterial = materialRepository.findById(id);
    if (optionalMaterial.isEmpty()) return Optional.empty();

    Material material = optionalMaterial.get();

    // Use updated title/description, falling back to current ones if missing
    String newTitle = dto.getTitle() != null ? dto.getTitle() : material.getTitle();
    String newDescription = dto.getDescription() != null ? dto.getDescription() : material.getDescription();

    MultipartFile file = dto.getFile();
    if (file != null && !file.isEmpty()) {
      try {
        String contentType = file.getContentType();

        // Delete old file if applicable
        if (material instanceof PDFMaterial pdf) {
          gridFsTemplate.delete(new Query(Criteria.where("_id").is(new ObjectId(pdf.getFileId()))));
        } else if (material instanceof MDMaterial md) {
          gridFsTemplate.delete(new Query(Criteria.where("_id").is(new ObjectId(md.getFileId()))));
        }

        ObjectId fileId = gridFsTemplate.store(file.getInputStream(), file.getOriginalFilename(), contentType);

        Material updatedMaterial;
        if ("application/pdf".equals(contentType)) {
          updatedMaterial = new PDFMaterial(
                  material.getId(),
                  newTitle,
                  newDescription,
                  fileId.toString(),
                  file.getOriginalFilename(),
                  file.getSize()
          );
        } else {
          updatedMaterial = new MDMaterial(
                  material.getId(),
                  newTitle,
                  newDescription,
                  fileId.toString(),
                  file.getOriginalFilename()
          );
        }

        return Optional.of(materialRepository.save(updatedMaterial));

      } catch (IOException e) {
        throw new RuntimeException("Failed to update file", e);
      }
    }

    // If it's a URL material and URL is updated
    if (dto.getUrl() != null && material instanceof URLMaterial) {
      URLMaterial updatedUrl = new URLMaterial(
              material.getId(),
              newTitle,
              newDescription,
              dto.getUrl()
      );
      return Optional.of(materialRepository.save(updatedUrl));
    }

    // Fallback: title/description-only update (no file or URL)
    material.setTitle(newTitle);
    material.setDescription(newDescription);
    return Optional.of(materialRepository.save(material));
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
