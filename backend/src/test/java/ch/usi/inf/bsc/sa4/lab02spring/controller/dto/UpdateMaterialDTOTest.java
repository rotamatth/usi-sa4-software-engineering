package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Update Material DTO Tests")
class UpdateMaterialDTOTest {

    @Test
    @DisplayName("Should create DTO with all fields")
    void testCreateWithAllFields() {
        MultipartFile file = new MockMultipartFile(
            "test.pdf",
            "test.pdf",
            "application/pdf",
            "test content".getBytes()
        );

        UpdateMaterialDTO dto = new UpdateMaterialDTO(
            "New Title",
            "New Description",
            "http://test.com",
            file
        );

        assertEquals("New Title", dto.getTitle());
        assertEquals("New Description", dto.getDescription());
        assertEquals("http://test.com", dto.getUrl());
        assertEquals(file, dto.getFile());
    }

    @Test
    @DisplayName("Should create DTO with partial fields")
    void testCreateWithPartialFields() {
        UpdateMaterialDTO dto = new UpdateMaterialDTO(
            "New Title",
            null,
            null,
            null
        );

        assertEquals("New Title", dto.getTitle());
        assertNull(dto.getDescription());
        assertNull(dto.getUrl());
        assertNull(dto.getFile());
    }

    @Test
    @DisplayName("Should allow setting title")
    void testSetTitle() {
        UpdateMaterialDTO dto = new UpdateMaterialDTO(null, null, null, null);
        dto.setTitle("New Title");
        assertEquals("New Title", dto.getTitle());
    }

    @Test
    @DisplayName("Should allow setting description")
    void testSetDescription() {
        UpdateMaterialDTO dto = new UpdateMaterialDTO(null, null, null, null);
        dto.setDescription("New Description");
        assertEquals("New Description", dto.getDescription());
    }

    @Test
    @DisplayName("Should allow setting URL")
    void testSetUrl() {
        UpdateMaterialDTO dto = new UpdateMaterialDTO(null, null, null, null);
        dto.setUrl("http://test.com");
        assertEquals("http://test.com", dto.getUrl());
    }

    @Test
    @DisplayName("Should allow setting file")
    void testSetFile() {
        UpdateMaterialDTO dto = new UpdateMaterialDTO(null, null, null, null);
        MultipartFile file = new MockMultipartFile(
            "test.pdf",
            "test.pdf",
            "application/pdf",
            "test content".getBytes()
        );
        dto.setFile(file);
        assertEquals(file, dto.getFile());
    }
}