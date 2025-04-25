package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Material DTO Tests")
class MaterialDTOTest {

    @Test
    @DisplayName("Should create PDFMaterialDTO with all fields")
    void testPDFMaterialDTO() {
        PDFMaterialDTO dto = new PDFMaterialDTO(
            "123",
            "Test PDF",
            "Test Description",
            "fileId123",
            "test.pdf",
            1024L
        );

        assertEquals("123", dto.getId());
        assertEquals("Test PDF", dto.getTitle());
        assertEquals("Test Description", dto.getDescription());
        assertEquals("fileId123", dto.getFileId());
        assertEquals("test.pdf", dto.getOriginalFilename());
        assertEquals(1024L, dto.getFileSize());
        assertEquals("pdf", dto.getContentType());
    }

    @Test
    @DisplayName("Should create URLMaterialDTO with all fields")
    void testURLMaterialDTO() {
        URLMaterialDTO dto = new URLMaterialDTO(
            "123",
            "Test URL",
            "Test Description",
            "http://test.com"
        );

        assertEquals("123", dto.getId());
        assertEquals("Test URL", dto.getTitle());
        assertEquals("Test Description", dto.getDescription());
        assertEquals("http://test.com", dto.getUrl());
        assertEquals("url", dto.getContentType());
    }

    @Test
    @DisplayName("Should create MDMaterialDTO with all fields")
    void testMDMaterialDTO() {
        MDMaterialDTO dto = new MDMaterialDTO(
            "123",
            "Test MD",
            "Test Description",
            "fileId123",
            "test.md"
        );

        assertEquals("123", dto.getId());
        assertEquals("Test MD", dto.getTitle());
        assertEquals("Test Description", dto.getDescription());
        assertEquals("fileId123", dto.getFileId());
        assertEquals("test.md", dto.getOriginalFilename());
        assertEquals("md", dto.getContentType());
    }

    @Test
    @DisplayName("Should create MaterialDTO from PDFMaterial")
    void testCreateDTOFromPDFMaterial() {
        PDFMaterial material = new PDFMaterial(
            "123",
            "Test PDF",
            "Test Description",
            "fileId123",
            "test.pdf",
            1024L
        );

        MaterialDTO dto = new MaterialDTO(material);

        assertEquals("123", dto.getId());
        assertEquals("Test PDF", dto.getTitle());
        assertEquals("Test Description", dto.getDescription());
        assertEquals("pdf", dto.getContentType());
    }

    @Test
    @DisplayName("Should create MaterialDTO from URLMaterial")
    void testCreateDTOFromURLMaterial() {
        URLMaterial material = new URLMaterial(
            "123",
            "Test URL",
            "Test Description",
            "http://test.com"
        );

        MaterialDTO dto = new MaterialDTO(material);

        assertEquals("123", dto.getId());
        assertEquals("Test URL", dto.getTitle());
        assertEquals("Test Description", dto.getDescription());
        assertEquals("url", dto.getContentType());
    }

    @Test
    @DisplayName("Should create MaterialDTO from MDMaterial")
    void testCreateDTOFromMDMaterial() {
        MDMaterial material = new MDMaterial(
            "123",
            "Test MD",
            "Test Description",
            "fileId123",
            "test.md"
        );

        MaterialDTO dto = new MaterialDTO(material);

        assertEquals("123", dto.getId());
        assertEquals("Test MD", dto.getTitle());
        assertEquals("Test Description", dto.getDescription());
        assertEquals("md", dto.getContentType());
    }
}