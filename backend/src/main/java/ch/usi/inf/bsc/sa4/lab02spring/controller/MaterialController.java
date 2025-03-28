package ch.usi.inf.bsc.sa4.lab02spring.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.service.MaterialService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/materials")
@Tag(name="Material Controller", description = "Everything that has to do with getting, creating and changing materials")
public class MaterialController {
    private MaterialService materialService;

    @Autowired
    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    /**
     * Returns the material with the given id. No DTO used.
     * @param id 
     * @return if the material exists, a 200 OK with the material, a 404 NOT FOUND otherwise
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Returns the material with the given id",
            description = "Returns the material with the given id. No DTO used."
    )
    public ResponseEntity<Material> getMaterial(@PathVariable String id) {
        return ResponseEntity.of(materialService.getMaterial(id));
    }

    /**
     * Returns all materials. No DTO used.
     * @return a list of all materials
     */
    @GetMapping
    @Operation(
            summary = "Returns all materials",
            description = "Returns all materials. No DTO used."
    )
    public List<Material> getAllMaterials() {
        return materialService.getAllMaterials();
    }

    /**
     * Creates a new material.
     * @param createMaterialDTO
     * @return the newly created material (not a DTO for now)
     */
    @PostMapping()
    @Operation(
            summary = "Creates a new material",
            description = "Creates a new material."
    )
    public Material createMaterial(@RequestBody CreateMaterialDTO createMaterialDTO) {
        return materialService.createMaterial(createMaterialDTO);
    }
    
}
