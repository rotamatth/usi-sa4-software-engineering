package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class MaterialService {
    private final MaterialRepository materialRepository;

    @Autowired
    public MaterialService(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    /**
     * Returns all materials.
     * @return a list of all materials
     */
    public List<Material> getAllMaterials() {
        return materialRepository.findAll();
    }

    /**
     * Looks for a material with the given id.
     * @param id
     * @return optional containing the material if found, empty otherwise
     */
    public Optional<Material> getMaterial(String id) {
        return materialRepository.findById(id);
    }

    /**
     * Creates a new material and persists it in the DB.
     * @param createMaterialDTO the data to create a new material
     * @return the newly created material
     */
    public Material createMaterial(CreateMaterialDTO createMaterialDTO) {
        String title = createMaterialDTO.title();
        String description = createMaterialDTO.description();
        String content = createMaterialDTO.content();
        Material newMaterial = new Material(title, description, content);
        return this.materialRepository.save(newMaterial);
    }

    public void deleteMaterial(String id) {
        this.materialRepository.deleteById(id);
    }

}
