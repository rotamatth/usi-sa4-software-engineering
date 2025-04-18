package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
//import ch.usi.inf.bsc.sa4.lab02spring.service.MaterialDtoConverter;
import ch.usi.inf.bsc.sa4.lab02spring.service.MaterialDtoConverter;
import ch.usi.inf.bsc.sa4.lab02spring.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import jakarta.validation.Valid;
import org.apache.catalina.Store;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;

/** REST controller for managing learning materials. */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/materials")
@Tag(
    name = "Material Controller",
    description = "This is the controller for managing learning materials.")
public class MaterialController {

  private final GridFsTemplate gridFsTemplate;
  private MaterialService materialService;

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
  @Operation(summary = "bla bla")
  public ResponseEntity<MaterialDTO> createMaterial(
          @ModelAttribute @Valid CreateMaterialDTO createMaterialDTO) {
      return ResponseEntity.of(materialService.createMaterial(createMaterialDTO).map(MaterialDTO::new));
  }

//  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//  @Operation(summary = "Create material with file upload")
//  public ResponseEntity<MaterialDTO> createMaterialWithFile(
//          @RequestPart String title,
//          @RequestPart String description,
//          @RequestPart(required = false) String url,
//          @RequestPart(required = false) MultipartFile file) throws IOException {
//
//    Material material;
//    if (file != null) {
//      String contentType = file.getContentType();
//      ObjectId fileId = gridFsTemplate.store(
//              file.getInputStream(),
//              file.getOriginalFilename(),
//              contentType
//      );
//
//      if ("application/pdf".equals(contentType)) {
//        material = new PDFMaterial(
//                title, description,
//                fileId.toString(), file.getOriginalFilename(),
//        );
//      } else {
//        material = new MDMaterial(
//                title, description,
//                fileId.toString(), file.getOriginalFilename()
//        );
//      }
//    } else if (url != null) {
//      material = new URLMaterial(title, description, url);
//    } else {
//      throw new IllegalArgumentException("Either URL or file must be provided");
//    }
//
//    Material saved = materialService.save(material);
//    return ResponseEntity.ok(dtoConverter.toDto(saved));
//  }



  /**
   * Updates an existing material. Supports partial updates.
   *
   * @param materialId the ID of the material to update
   * @param updateMaterialDTO the new values for title, description, or content (can be partial)
   * @return the updated material, if it exists
   */
//  @PatchMapping("/{materialId}")
//  @Operation(
//          summary = "Update an existing material",
//          description = "Edits the specified material. Supports partial updates via UpdateMaterialDTO.")
//  public ResponseEntity<MaterialDTO> updateMaterial(
//          @PathVariable String materialId,
//          @RequestBody UpdateMaterialDTO updateMaterialDTO) {
//
//    Optional<Material> updated = materialService.updateMaterial(materialId, updateMaterialDTO);
//    return ResponseEntity.ok(updated.map(MaterialDTO::new));
//  }
}
