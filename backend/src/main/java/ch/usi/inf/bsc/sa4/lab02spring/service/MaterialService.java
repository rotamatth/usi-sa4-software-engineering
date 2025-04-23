package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service class for managing materials.
 * Provides methods for creating, retrieving, updating, and deleting materials,
 * as well as handling file storage in GridFS.
 */
@Service
public class MaterialService {

    private static final Logger LOG = LoggerFactory.getLogger(MaterialService.class);
    private static final String CONTENT_TYPE_PDF = "application/pdf";
    private static final String CONTENT_TYPE_MARKDOWN = "text/markdown";

    /**
     * The repository used to perform database operations on Material entities.
     */
    private final MaterialRepository materialRepository;

    /**
     * Template for interacting with MongoDB GridFS for file storage.
     */
    private final GridFsTemplate gridFsTemplate;

    /**
     * Constructs a new MaterialService with the specified MaterialRepository.
     * This constructor is used for dependency injection of the repository.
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
            final String title = createMaterialDTO.getTitle();
            final String description = createMaterialDTO.getDescription();

            final Material newMaterial;

            if (createMaterialDTO.getUrl() != null
                    && !createMaterialDTO.getUrl().isEmpty()
                    && !"null".equals(createMaterialDTO.getUrl())) {
                newMaterial = new URLMaterial(title, description, createMaterialDTO.getUrl());
            } else if (createMaterialDTO.getFile() != null && !createMaterialDTO.getFile().isEmpty()) {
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
                throw new IllegalArgumentException("Both file and URL are missing or invalid.");
            }

            return Optional.of(this.materialRepository.save(newMaterial));
        } catch (Exception e) {
            LOG.error("Failed to create material: {}", e.getMessage(), e);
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
    public Optional<Material> updateMaterial(String id, UpdateMaterialDTO dto) {
        Optional<Material> optionalMaterial = materialRepository.findById(id);
        if (optionalMaterial.isEmpty()) return Optional.empty();

        Material material = optionalMaterial.get();

        String newTitle = dto.getTitle() != null ? dto.getTitle() : material.getTitle();
        String newDescription =
                dto.getDescription() != null ? dto.getDescription() : material.getDescription();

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

                final ObjectId fileId =
                        gridFsTemplate.store(file.getInputStream(), file.getOriginalFilename(), contentType);

                Material updatedMaterial;
                if (CONTENT_TYPE_PDF.equals(contentType)) {
                    updatedMaterial =
                            new PDFMaterial(
                                    material.getId(),
                                    newTitle,
                                    newDescription,
                                    fileId.toString(),
                                    file.getOriginalFilename(),
                                    file.getSize());
                } else {
                    updatedMaterial =
                            new MDMaterial(
                                    material.getId(),
                                    newTitle,
                                    newDescription,
                                    fileId.toString(),
                                    file.getOriginalFilename());
                }

                return Optional.of(materialRepository.save(updatedMaterial));

            } catch (IOException e) {
                LOG.error("Failed to update file: {}", e.getMessage(), e);
            }
        }

        if (dto.getUrl() != null && material instanceof URLMaterial) {
            URLMaterial updatedUrl =
                    new URLMaterial(material.getId(), newTitle, newDescription, dto.getUrl());
            return Optional.of(materialRepository.save(updatedUrl));
        }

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
