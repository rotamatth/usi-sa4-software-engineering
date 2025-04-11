package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Material;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@DisplayName("Material Service Tests")
@ExtendWith(MockitoExtension.class)
public class MaterialServiceTest {
    @Mock private MaterialRepository materialRepository;

    @InjectMocks private MaterialService materialService;

    @Test
    @DisplayName("Should create and return a new material")
    void createMaterial_shouldReturnCreatedMaterial() {
        // Given
        CreateMaterialDTO createDTO = new CreateMaterialDTO("Intro to Java", "Basics of Java", "Video content");
        Material savedMaterial = new Material("Intro to Java", "Basics of Java", "Video content");
        savedMaterial.setId("generated-id");

        when(materialRepository.save(any(Material.class))).thenReturn(savedMaterial);

        // When
        Optional<Material> result = materialService.createMaterial(createDTO);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Intro to Java", result.get().getTitle());
        assertEquals("Basics of Java", result.get().getDescription());
        assertEquals("Video content", result.get().getContent());
    }

    @Test
    @DisplayName("Should return empty when repository throws exception")
    void createMaterial_shouldReturnEmptyOnException() {
        // Given
        CreateMaterialDTO createDTO = new CreateMaterialDTO("Faulty", "This will fail", "Oops");

        doThrow(new RuntimeException("DB error")).when(materialRepository).save(any(Material.class));

        // When
        Optional<Material> result = materialService.createMaterial(createDTO);

        // Then
        assertTrue(result.isEmpty());
    }


    @Test
    @DisplayName("Should update only the title")
    void updateMaterial_shouldUpdateOnlyTitle() {
        String id = "1";
        Material existing = new Material("Old Title", "Old Desc", "Old Content");
        existing.setId(id);

        UpdateMaterialDTO dto = new UpdateMaterialDTO("New Title", null, null);

        when(materialRepository.findById(id)).thenReturn(Optional.of(existing));
        when(materialRepository.save(any(Material.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Material> result = materialService.updateMaterial(id, dto);

        assertTrue(result.isPresent());
        assertEquals("New Title", result.get().getTitle());
        assertEquals("Old Desc", result.get().getDescription());
        assertEquals("Old Content", result.get().getContent());
    }

    @Test
    @DisplayName("Should update only the description")
    void updateMaterial_shouldUpdateOnlyDescription() {
        String id = "2";
        Material existing = new Material("Old Title", "Old Desc", "Old Content");
        existing.setId(id);

        UpdateMaterialDTO dto = new UpdateMaterialDTO(null, "New Description", null);

        when(materialRepository.findById(id)).thenReturn(Optional.of(existing));
        when(materialRepository.save(any(Material.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Material> result = materialService.updateMaterial(id, dto);

        assertTrue(result.isPresent());
        assertEquals("Old Title", result.get().getTitle());
        assertEquals("New Description", result.get().getDescription());
        assertEquals("Old Content", result.get().getContent());
    }

    @Test
    @DisplayName("Should update only the content")
    void updateMaterial_shouldUpdateOnlyContent() {
        String id = "3";
        Material existing = new Material("Old Title", "Old Desc", "Old Content");
        existing.setId(id);

        UpdateMaterialDTO dto = new UpdateMaterialDTO(null, null, "Updated Content");

        when(materialRepository.findById(id)).thenReturn(Optional.of(existing));
        when(materialRepository.save(any(Material.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Material> result = materialService.updateMaterial(id, dto);

        assertTrue(result.isPresent());
        assertEquals("Old Title", result.get().getTitle());
        assertEquals("Old Desc", result.get().getDescription());
        assertEquals("Updated Content", result.get().getContent());
    }

    @Test
    @DisplayName("Should update the entire material")
    void updateMaterial_shouldUpdateAndReturnMaterial() {
        String id = "123";
        Material existing = new Material("Old Title", "Old Desc", "Old Content");
        existing.setId(id);
        UpdateMaterialDTO updateDTO = new UpdateMaterialDTO("New Title", "New Desc", "New Content");

        when(materialRepository.findById(id)).thenReturn(Optional.of(existing));
        when(materialRepository.save(any(Material.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Material> result = materialService.updateMaterial(id, updateDTO);

        assertTrue(result.isPresent());
        assertEquals("New Title", result.get().getTitle());
        assertEquals("New Desc", result.get().getDescription());
        assertEquals("New Content", result.get().getContent());
    }

    @Test
    @DisplayName("Should return empty when trying to update non-existent material")
    void updateMaterial_shouldReturnEmptyIfNotFound() {
        String id = "nonexistent-id";
        UpdateMaterialDTO updateDTO = new UpdateMaterialDTO("New Title", "New Desc", "New Content");

        when(materialRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Material> result = materialService.updateMaterial(id, updateDTO);

        assertTrue(result.isEmpty());
    }

}
