package ch.usi.inf.bsc.sa4.lab02spring.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.service.MaterialService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/materials")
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
    public ResponseEntity<Material> getMaterial(@PathVariable String id) {
        return ResponseEntity.of(materialService.getMaterial(id));
    }

    /**
     * Returns all materials. No DTO used.
     * @return a list of all materials
     */
    @GetMapping
    public List<Material> getAllMaterials() {
        return materialService.getAllMaterials();
    }
}
