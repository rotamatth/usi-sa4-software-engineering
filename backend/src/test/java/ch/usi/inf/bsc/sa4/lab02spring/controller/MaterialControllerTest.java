package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UpdateMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.repository.MaterialRepository;
import ch.usi.inf.bsc.sa4.lab02spring.service.MaterialService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MaterialController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = {MaterialController.class, MaterialService.class})
@DisplayName("Material Controller Tests")
class MaterialControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private MaterialRepository materialRepository;
  @MockitoBean private GridFsTemplate gridFsTemplate;
  @MockitoBean private MaterialService materialService;

  @Test
  @DisplayName("GET /materials/{id} should return material when exists")
  void getMaterial_ShouldReturnMaterial_WhenExists() throws Exception {
    // Given
    String materialId = "123";
    URLMaterial material =
        new URLMaterial(materialId, "Title", "Description", "http://example.com");
    when(materialService.getMaterial(materialId)).thenReturn(Optional.of(material));

    // When/Then
    mockMvc
        .perform(get("/materials/{id}", materialId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(materialId))
        .andExpect(jsonPath("$.title").value("Title"))
        .andExpect(jsonPath("$.description").value("Description"))
        .andExpect(jsonPath("$.contentType").value("url"));
  }

  @Test
  @DisplayName("GET /materials/{id} should return 404 when material not found")
  void getMaterial_ShouldReturn404_WhenNotFound() throws Exception {
    // Given
    String materialId = "123";
    when(materialService.getMaterial(materialId)).thenReturn(Optional.empty());

    // When/Then
    mockMvc.perform(get("/materials/{id}", materialId)).andExpect(status().isNotFound());
  }

  @Test
  @DisplayName("GET /materials should return all materials")
  void getAllMaterials_ShouldReturnAllMaterials() throws Exception {
    // Given
    URLMaterial material1 = new URLMaterial("1", "Title 1", "Desc 1", "http://example1.com");
    URLMaterial material2 = new URLMaterial("2", "Title 2", "Desc 2", "http://example2.com");
    when(materialService.getAllMaterials()).thenReturn(List.of(material1, material2));

    // When/Then
    mockMvc
        .perform(get("/materials"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value("1"))
        .andExpect(jsonPath("$[1].id").value("2"))
        .andExpect(jsonPath("$[0].title").value("Title 1"))
        .andExpect(jsonPath("$[1].title").value("Title 2"));
  }

  @Test
  @DisplayName("POST /materials should create new material")
  void createMaterial_ShouldCreateNewMaterial() throws Exception {
    // Given
    MockMultipartFile file =
        new MockMultipartFile(
            "file",
            "test.pdf",
            MediaType.APPLICATION_PDF_VALUE,
            "PDF content".getBytes(StandardCharsets.UTF_8));
    PDFMaterial createdMaterial =
        new PDFMaterial("123", "Test PDF", "Test Description", "fileId", "test.pdf", 1024L);
    when(materialService.createMaterial(any(CreateMaterialDTO.class)))
        .thenReturn(Optional.of(createdMaterial));

    // When/Then
    mockMvc
        .perform(
            multipart("/materials")
                .file(file)
                .param("title", "Test PDF")
                .param("description", "Test Description"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("123"))
        .andExpect(jsonPath("$.title").value("Test PDF"))
        .andExpect(jsonPath("$.description").value("Test Description"))
        .andExpect(jsonPath("$.contentType").value("pdf"));
  }

  @Test
  @DisplayName("PATCH /materials/{id} should update material")
  void updateMaterial_ShouldUpdateMaterial() throws Exception {
    // Given
    String materialId = "123";
    MockMultipartFile file =
        new MockMultipartFile(
            "file",
            "updated.pdf",
            MediaType.APPLICATION_PDF_VALUE,
            "Updated PDF content".getBytes(StandardCharsets.UTF_8));
    PDFMaterial updatedMaterial =
        new PDFMaterial(
            materialId, "Updated Title", "Updated Description", "newFileId", "updated.pdf", 2048L);
    when(materialService.updateMaterial(any(), any(UpdateMaterialDTO.class)))
        .thenReturn(Optional.of(updatedMaterial));

    // When/Then
    mockMvc
        .perform(
            multipart("/materials/{id}", materialId)
                .file(file)
                .param("title", "Updated Title")
                .param("description", "Updated Description")
                .with(
                    request -> {
                      request.setMethod("PATCH");
                      return request;
                    }))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(materialId))
        .andExpect(jsonPath("$.title").value("Updated Title"))
        .andExpect(jsonPath("$.description").value("Updated Description"))
        .andExpect(jsonPath("$.contentType").value("pdf"));
  }

  @Test
  @DisplayName("PATCH /materials/{id} should return 404 when material not found")
  void updateMaterial_ShouldReturn404_WhenNotFound() throws Exception {
    // Given
    String materialId = "123";
    MockMultipartFile file =
        new MockMultipartFile(
            "file",
            "test.pdf",
            MediaType.APPLICATION_PDF_VALUE,
            "PDF content".getBytes(StandardCharsets.UTF_8));
    when(materialService.updateMaterial(any(), any(UpdateMaterialDTO.class)))
        .thenReturn(Optional.empty());

    // When/Then
    mockMvc
        .perform(
            multipart("/materials/{id}", materialId)
                .file(file)
                .param("title", "Updated Title")
                .param("description", "Updated Description")
                .with(
                    request -> {
                      request.setMethod("PATCH");
                      return request;
                    }))
        .andExpect(status().isNotFound());
  }
}
