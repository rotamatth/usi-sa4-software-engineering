package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.web.multipart.MultipartFile;

@DisplayName("Material Service Tests")
@ExtendWith(MockitoExtension.class)
class MaterialServiceTest {

  @Mock private MaterialRepository materialRepository;
  @Mock private GridFsTemplate gridFsTemplate;
  @InjectMocks private MaterialService materialService;

  @Test
  @DisplayName("Should create and return a new PDFMaterial")
  void createMaterial_shouldReturnPDFMaterial() throws IOException {
    // Given
    MultipartFile file = mock(MultipartFile.class);
    when(file.getContentType()).thenReturn("application/pdf");
    when(file.getOriginalFilename()).thenReturn("lecture.pdf");
    when(file.getSize()).thenReturn(1024L);
    when(file.getInputStream()).thenReturn(null);

    CreateMaterialDTO createDTO = new CreateMaterialDTO("Intro to AI", "Basics of AI", null, file);
    ObjectId fileId = new ObjectId();
    when(gridFsTemplate.store(any(), eq("lecture.pdf"), eq("application/pdf"))).thenReturn(fileId);

    PDFMaterial savedMaterial =
        new PDFMaterial("Intro to AI", "Basics of AI", fileId.toString(), "lecture.pdf", 1024L);
    savedMaterial.setId("generated-id");
    when(materialRepository.save(any(PDFMaterial.class))).thenReturn(savedMaterial);

    // When
    Optional<AbstractMaterial> result = materialService.createMaterial(createDTO);

    // Then
    assertTrue(result.isPresent());
    assertTrue(result.get() instanceof PDFMaterial);
    PDFMaterial pdfMaterial = (PDFMaterial) result.get();
    assertEquals("generated-id", pdfMaterial.getId());
    assertEquals("Intro to AI", pdfMaterial.getTitle());
    assertEquals("Basics of AI", pdfMaterial.getDescription());
    assertEquals(fileId.toString(), pdfMaterial.getFileId());
    assertEquals("lecture.pdf", pdfMaterial.getOriginalFilename());
    assertEquals(1024L, pdfMaterial.getFileSize());

    verify(gridFsTemplate).store(any(), eq("lecture.pdf"), eq("application/pdf"));
    verify(materialRepository).save(any(PDFMaterial.class));
  }

  @Test
  @DisplayName("Should create and return a new URLMaterial")
  void createMaterial_shouldReturnURLMaterial() {
    // Given
    CreateMaterialDTO createDTO =
        new CreateMaterialDTO("Intro to AI", "Basics of AI", "http://example.com", null);

    URLMaterial savedMaterial =
        new URLMaterial("Intro to AI", "Basics of AI", "http://example.com");
    savedMaterial.setId("generated-id");
    when(materialRepository.save(any(URLMaterial.class))).thenReturn(savedMaterial);

    // When
    Optional<AbstractMaterial> result = materialService.createMaterial(createDTO);

    // Then
    assertTrue(result.isPresent());
    assertTrue(result.get() instanceof URLMaterial);
    URLMaterial urlMaterial = (URLMaterial) result.get();
    assertEquals("generated-id", urlMaterial.getId());
    assertEquals("Intro to AI", urlMaterial.getTitle());
    assertEquals("Basics of AI", urlMaterial.getDescription());
    assertEquals("http://example.com", urlMaterial.getUrl());

    verify(materialRepository).save(any(URLMaterial.class));
    verifyNoInteractions(gridFsTemplate);
  }

  @Test
  @DisplayName("Should create and return a new MDMaterial")
  void createMaterial_shouldReturnMDMaterial() throws IOException {
    // Given
    MultipartFile file = mock(MultipartFile.class);
    when(file.getContentType()).thenReturn("text/markdown");
    when(file.getOriginalFilename()).thenReturn("lecture.md");
    when(file.getSize()).thenReturn(512L);
    when(file.getInputStream()).thenReturn(null);

    CreateMaterialDTO createDTO = new CreateMaterialDTO("Intro to AI", "Basics of AI", null, file);
    ObjectId fileId = new ObjectId();
    when(gridFsTemplate.store(any(), eq("lecture.md"), eq("text/markdown"))).thenReturn(fileId);

    MDMaterial savedMaterial =
        new MDMaterial("Intro to AI", "Basics of AI", fileId.toString(), "lecture.md");
    savedMaterial.setId("generated-id");
    when(materialRepository.save(any(MDMaterial.class))).thenReturn(savedMaterial);

    // When
    Optional<AbstractMaterial> result = materialService.createMaterial(createDTO);

    // Then
    assertTrue(result.isPresent());
    assertTrue(result.get() instanceof MDMaterial);
    MDMaterial mdMaterial = (MDMaterial) result.get();
    assertEquals("generated-id", mdMaterial.getId());
    assertEquals("Intro to AI", mdMaterial.getTitle());
    assertEquals("Basics of AI", mdMaterial.getDescription());
    assertEquals(fileId.toString(), mdMaterial.getFileId());
    assertEquals("lecture.md", mdMaterial.getOriginalFilename());

    verify(gridFsTemplate).store(any(), eq("lecture.md"), eq("text/markdown"));
    verify(materialRepository).save(any(MDMaterial.class));
  }

  @Test
  @DisplayName("Should return empty when material not found")
  void getMaterial_shouldReturnEmptyWhenNotFound() {
    // Given
    String id = "non-existent-id";
    when(materialRepository.findById(id)).thenReturn(Optional.empty());

    // When
    Optional<AbstractMaterial> result = materialService.getMaterial(id);

    // Then
    assertTrue(result.isEmpty());
    verify(materialRepository).findById(id);
  }

  @Test
  @DisplayName("Should return material when found")
  void getMaterial_shouldReturnMaterial() {
    // Given
    String id = "existing-id";
    URLMaterial material = new URLMaterial(id, "Test", "Description", "http://test.com");
    when(materialRepository.findById(id)).thenReturn(Optional.of(material));

    // When
    Optional<AbstractMaterial> result = materialService.getMaterial(id);

    // Then
    assertTrue(result.isPresent());
    assertEquals(material, result.get());
    verify(materialRepository).findById(id);
  }

  @Test
  @DisplayName("Should return all materials")
  void getAllMaterials_shouldReturnAllMaterials() {
    // Given
    List<AbstractMaterial> materials =
        Arrays.asList(
            new URLMaterial("1", "Test1", "Desc1", "http://test1.com"),
            new URLMaterial("2", "Test2", "Desc2", "http://test2.com"));
    when(materialRepository.findAll()).thenReturn(materials);

    // When
    List<AbstractMaterial> result = materialService.getAllMaterials();

    // Then
    assertEquals(2, result.size());
    assertEquals(materials, result);
    verify(materialRepository).findAll();
  }

  @Test
  @DisplayName("Should delete material")
  void deleteMaterial_shouldDeleteMaterial() {
    // Given
    String id = "material-id";

    // When
    materialService.deleteMaterial(id);

    // Then
    verify(materialRepository).deleteById(id);
  }

  @Test
  @DisplayName("Should update URL material")
  void updateMaterial_shouldUpdateURLMaterial() {
    // Given
    String id = "material-id";
    URLMaterial existingMaterial =
        new URLMaterial(id, "Old Title", "Old Description", "http://old.com");
    UpdateMaterialDTO updateDTO =
        new UpdateMaterialDTO("New Title", "New Description", "http://new.com", null);

    when(materialRepository.findById(id)).thenReturn(Optional.of(existingMaterial));
    URLMaterial updatedMaterial =
        new URLMaterial(id, "New Title", "New Description", "http://new.com");
    when(materialRepository.save(any(URLMaterial.class))).thenReturn(updatedMaterial);

    // When
    Optional<AbstractMaterial> result = materialService.updateMaterial(id, updateDTO);

    // Then
    assertTrue(result.isPresent());
    assertEquals("New Title", result.get().getTitle());
    assertEquals("New Description", result.get().getDescription());
    assertTrue(result.get() instanceof URLMaterial);
    assertEquals("http://new.com", ((URLMaterial) result.get()).getUrl());

    verify(materialRepository).findById(id);
    verify(materialRepository).save(any(URLMaterial.class));
  }

  @Test
  @DisplayName("Should return empty when updating non-existent material")
  void updateMaterial_shouldReturnEmptyWhenNotFound() {
    // Given
    String id = "non-existent-id";
    UpdateMaterialDTO updateDTO = new UpdateMaterialDTO("New Title", "New Description", null, null);
    when(materialRepository.findById(id)).thenReturn(Optional.empty());

    // When
    Optional<AbstractMaterial> result = materialService.updateMaterial(id, updateDTO);

    // Then
    assertTrue(result.isEmpty());
    verify(materialRepository).findById(id);
    verifyNoMoreInteractions(materialRepository);
  }

  @Test
  @DisplayName("Should set topic ID for a material")
  void setTopicid_shouldSetTopicId() {
    // Given
    String materialId = "material-id";
    String topicId = "topic-id";
    URLMaterial material =
        new URLMaterial(materialId, "Test Title", "Test Description", "http://test.com");
    when(materialRepository.findById(materialId)).thenReturn(Optional.of(material));
    material.setTopicid(topicId);
    when(materialRepository.save(material)).thenReturn(material);

    // When
    Optional<AbstractMaterial> result = materialService.setTopicid(materialId, topicId);

    // Then
    assertTrue(result.isPresent());
    assertEquals(topicId, result.get().getTopicid());
    verify(materialRepository).findById(materialId);
    verify(materialRepository).save(material);
  }

  @Test
  @DisplayName("Should return empty when material not found")
  void setTopicid_shouldReturnEmptyWhenMaterialNotFound() {
    // Given
    String materialId = "non-existent-id";
    String topicId = "topic-id";
    when(materialRepository.findById(materialId)).thenReturn(Optional.empty());

    // When
    Optional<AbstractMaterial> result = materialService.setTopicid(materialId, topicId);

    // Then
    assertTrue(result.isEmpty());
    verify(materialRepository).findById(materialId);
    verifyNoMoreInteractions(materialRepository);
  }
}
