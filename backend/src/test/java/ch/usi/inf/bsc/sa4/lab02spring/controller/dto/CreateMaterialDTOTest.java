package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

@DisplayName("Create Material DTO Tests")
class CreateMaterialDTOTest {

  @Test
  @DisplayName("Should create DTO with URL")
  void testCreateWithURL() {
    CreateMaterialDTO dto =
        new CreateMaterialDTO(
            "Test Title", "Test Description", "https://en.wikipedia.org/wiki/Hyperlink", null);

    assertEquals("Test Title", dto.getTitle());
    assertEquals("Test Description", dto.getDescription());
    assertEquals("https://en.wikipedia.org/wiki/Hyperlink", dto.getUrl());
    assertNull(dto.getFile());
    assertTrue(dto.isValid());
  }

  @Test
  @DisplayName("Should create DTO with file")
  void testCreateWithFile() {
    MultipartFile file =
        new MockMultipartFile("test.pdf", "test.pdf", "application/pdf", "test content".getBytes());

    CreateMaterialDTO dto = new CreateMaterialDTO("Test Title", "Test Description", null, file);

    assertEquals("Test Title", dto.getTitle());
    assertEquals("Test Description", dto.getDescription());
    assertNull(dto.getUrl());
    assertEquals(file, dto.getFile());
    assertTrue(dto.isValid());
  }

  @Test
  @DisplayName("Should be invalid with both URL and file")
  void testInvalidWithBothUrlAndFile() {
    MultipartFile file =
        new MockMultipartFile("test.pdf", "test.pdf", "application/pdf", "test content".getBytes());

    CreateMaterialDTO dto =
        new CreateMaterialDTO(
            "Test Title", "Test Description", "https://en.wikipedia.org/wiki/Hyperlink", file);

    assertFalse(dto.isValid());
  }

  @Test
  @DisplayName("Should be invalid when file is valid but URL is invalid")
  void testInvalidWithValidFileAndInvalidUrl() {
    MultipartFile file =
        new MockMultipartFile(
            "test.pdf",
            "test.pdf",
            "application/pdf",
            "test content".getBytes(StandardCharsets.UTF_8));

    CreateMaterialDTO dto =
        new CreateMaterialDTO("Test Title", "Test Description", "www.invalid-url", file);

    assertFalse(dto.isValid());
  }

  @Test
  @DisplayName("Should be invalid with neither URL nor file")
  void testInvalidWithNeitherUrlNorFile() {
    CreateMaterialDTO dto = new CreateMaterialDTO("Test Title", "Test Description", null, null);

    assertFalse(dto.isValid());
  }

  @Test
  @DisplayName("Should be invalid with empty URL")
  void testInvalidWithEmptyUrl() {
    CreateMaterialDTO dto = new CreateMaterialDTO("Test Title", "Test Description", "", null);

    assertFalse(dto.isValid());
  }

  @Test
  @DisplayName("Should be invalid with empty file")
  void testInvalidWithEmptyFile() {
    MultipartFile file =
        new MockMultipartFile("test.pdf", "test.pdf", "application/pdf", new byte[0]);

    CreateMaterialDTO dto = new CreateMaterialDTO("Test Title", "Test Description", null, file);

    assertFalse(dto.isValid());
  }
}
