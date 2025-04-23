package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.service.MaterialService;
import ch.usi.inf.bsc.sa4.lab02spring.utils.MaterialDtoConverter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for managing learning materials. */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/materials")
@Tag(
    name = "Material Controller",
    description = "This is the controller for managing learning materials.")
public class MaterialController {
  /** Managing Files */
  private final GridFsTemplate gridFsTemplate;

  /** The MaterialService instance for managing materials. */
  private MaterialService materialService;

  /**
   * Constructs a new MaterialController with the specified MaterialService and GridFsTemplate.
   *
   * @param materialService the service used to manage materials
   * @param gridFsTemplate the template used for file handling
   */
  @Autowired
  public MaterialController(MaterialService materialService, GridFsTemplate gridFsTemplate) {
    this.materialService = materialService;
    this.gridFsTemplate = gridFsTemplate;
  }

  /**
   * Retrieves a material by its ID.
   *
   * @param id the ID of the material
   * @return 200 OK with the material if found, 404 NOT FOUND otherwise
   */
  @GetMapping("/{id}")
  @Operation(
      summary = "Get material by ID",
      description = "Retrieves a specific material using its unique identifier.")
  public ResponseEntity<MaterialDTO> getMaterial(@PathVariable String id) {
    return ResponseEntity.of(materialService.getMaterial(id).map(MaterialDtoConverter::toDto));
  }

  /**
   * Retrieves all materials in the system.
   *
   * @return a list of all materials
   */
  @GetMapping
  @Operation(
      summary = "Get all materials",
      description = "Retrieves a list of all available materials.")
  public List<MaterialDTO> getAllMaterials() {
    return materialService.getAllMaterials().stream().map(MaterialDTO::new).toList();
  }

  /**
   * Creates a new material.
   *
   * @param createMaterialDTO the DTO containing title, description, and content
   * @return the newly created material wrapped in a ResponseEntity
   */
  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @Operation(
      summary = "Create a new material",
      description = "Creates a new material based on the CreateMaterialDTO")
  public ResponseEntity<MaterialDTO> createMaterial(
      @ModelAttribute @Valid CreateMaterialDTO createMaterialDTO) {
    return ResponseEntity.of(
        materialService.createMaterial(createMaterialDTO).map(MaterialDTO::new));
  }

  /**
   * Updates an existing material. Supports partial updates.
   *
   * @param materialId the ID of the material to update
   * @param updateMaterialDTO the new values for title, description, or content (can be partial)
   * @return the updated material, if it exists
   */
  @PatchMapping(path = "/{materialId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @Operation(
      summary = "Update a material by it's ID",
      description =
          """
           Updates a material with data from UpdateMaterialDTO,
           for now it is exactly the same as the CreateMaterialDTO.""")
  public ResponseEntity<MaterialDTO> updateMaterial(
      @PathVariable String materialId, @ModelAttribute UpdateMaterialDTO updateMaterialDTO) {

    final Optional<Material> updated =
        materialService.updateMaterial(materialId, updateMaterialDTO);

    return updated
        .map(MaterialDtoConverter::toDto)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }
}
