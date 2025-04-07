package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.service.MaterialService;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/materials")
@Tag(
    name = "Material Controller",
    description = "Everything that has to do with getting, creating and changing materials")
public class MaterialController {
  private MaterialService materialService;

  @Autowired
  public MaterialController(MaterialService materialService) {
    this.materialService = materialService;
  }

  /**
   * Returns the material with the given id. No DTO used.
   *
   * @param id
   * @return if the material exists, a 200 OK with the material, a 404 NOT FOUND otherwise
   */
  @GetMapping("/{id}")
  @Operation(
      summary = "Returns the material with the given id",
      description = "Returns the material with the given id. No DTO used.")
  public ResponseEntity<Material> getMaterial(@PathVariable String id) {
    return ResponseEntity.of(materialService.getMaterial(id));
  }

  /**
   * Returns all materials. No DTO used.
   *
   * @return a list of all materials
   */
  @GetMapping
  @Operation(summary = "Returns all materials", description = "Returns all materials. No DTO used.")
  public List<Material> getAllMaterials() {
    return materialService.getAllMaterials();
  }

  /**
   * Creates a new material.
   *
   * @param createMaterialDTO
   * @return the newly created material (not a DTO for now)
   */
  @PostMapping()
  @Operation(summary = "Creates a new material", description = "Creates a new material.")
  public Material createMaterial(@RequestBody CreateMaterialDTO createMaterialDTO) {
    return materialService.createMaterial(createMaterialDTO);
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
  public ResponseEntity<Material> updateMaterial(
      @PathVariable String materialId, @RequestBody UpdateMaterialDTO updateMaterialDTO) {
    return ResponseEntity.of(materialService.updateMaterial(materialId, updateMaterialDTO));
  }
}
