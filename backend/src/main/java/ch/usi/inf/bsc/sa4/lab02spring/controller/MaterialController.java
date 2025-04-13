package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing learning materials.
 */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/materials")
@Tag(
        name = "Material Controller",
        description = "This is the controller for managing learning materials."
)
public class MaterialController {

  private MaterialService materialService;

  @Autowired
  public MaterialController(MaterialService materialService) {
    this.materialService = materialService;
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
          description = "Retrieves a specific material using its unique identifier."
  )
  public ResponseEntity<MaterialDTO> getMaterial(@PathVariable String id) {
    return ResponseEntity.of(materialService.getMaterial(id).map(MaterialDTO::new));
  }

  /**
   * Returns all materials.
   *
   * @return a list of all materials
   */
  @GetMapping
  @Operation(summary = "Returns all materials", description = "Returns all materials.")
  public List<MaterialDTO> getAllMaterials() {
    return materialService.getAllMaterials().stream().map(MaterialDTO::new).toList();
  }

  /**
   * Creates a new material.
   *
   * @param createMaterialDTO
   * @return the newly created material
   */
  @PostMapping()
  @Operation(summary = "Creates a new material", description = "Creates a new material.")
  public ResponseEntity<MaterialDTO> createMaterial(
      @RequestBody CreateMaterialDTO createMaterialDTO) {
    return ResponseEntity.of(
        materialService.createMaterial(createMaterialDTO).map(MaterialDTO::new));
  }

  /**
   * Edits the specified material. Supports partial updates.
   *
   * @param materialId the id of the material to be changed
   * @param updateMaterialDTO full or partial(!) DTO accepted
   * @return response entity, 200 for OK, material changed
   */
  @PatchMapping("/{materialId}")
  @Operation(
      summary = "Edits the specified material. Supports partial updates.",
      description =
          "Edits the specified material. Supports partial updates. Uses UpdateMaterialDTO which is for now the same as CreateMaterialDTO.")
  public ResponseEntity<MaterialDTO> updateMaterial(
      @PathVariable String materialId, @RequestBody UpdateMaterialDTO updateMaterialDTO) {
    return ResponseEntity.of(
        materialService.updateMaterial(materialId, updateMaterialDTO).map(MaterialDTO::new));
  }
}
