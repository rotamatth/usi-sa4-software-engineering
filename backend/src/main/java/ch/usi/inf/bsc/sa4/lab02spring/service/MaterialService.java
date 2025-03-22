package ch.usi.inf.bsc.sa4.lab02spring.service;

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
}
