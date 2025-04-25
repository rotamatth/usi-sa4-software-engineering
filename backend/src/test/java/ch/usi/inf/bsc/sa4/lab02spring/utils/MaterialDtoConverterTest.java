package ch.usi.inf.bsc.sa4.lab02spring.utils;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.PDFMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MDMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.URLMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.PDFMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.MDMaterial;
import ch.usi.inf.bsc.sa4.lab02spring.model.URLMaterial;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Material DTO Converter Tests")
class MaterialDtoConverterTest {

    @Test
    @DisplayName("Should convert PDFMaterial to DTO")
    void testToDtoWithPDFMaterial() {
        PDFMaterial material = new PDFMaterial(
            "123",
            "Test PDF",
            "Test Description",
            "fileId123",
            "test.pdf",
            1024L
        );

        MaterialDTO dto = MaterialDtoConverter.toDto(material);

        assertTrue(dto instanceof PDFMaterialDTO);
        PDFMaterialDTO pdfDto = (PDFMaterialDTO) dto;
        assertEquals("123", pdfDto.getId());
        assertEquals("Test PDF", pdfDto.getTitle());
        assertEquals("Test Description", pdfDto.getDescription());
        assertEquals("pdf", pdfDto.getContentType());
        assertEquals("fileId123", pdfDto.getFileId());
        assertEquals("test.pdf", pdfDto.getOriginalFilename());
        assertEquals(1024L, pdfDto.getFileSize());
    }

    @Test
    @DisplayName("Should convert MDMaterial to DTO")
    void testToDtoWithMDMaterial() {
        MDMaterial material = new MDMaterial(
            "123",
            "Test MD",
            "Test Description",
            "fileId123",
            "test.md"
        );

        MaterialDTO dto = MaterialDtoConverter.toDto(material);

        assertTrue(dto instanceof MDMaterialDTO);
        MDMaterialDTO mdDto = (MDMaterialDTO) dto;
        assertEquals("123", mdDto.getId());
        assertEquals("Test MD", mdDto.getTitle());
        assertEquals("Test Description", mdDto.getDescription());
        assertEquals("md", mdDto.getContentType());
        assertEquals("fileId123", mdDto.getFileId());
        assertEquals("test.md", mdDto.getOriginalFilename());
    }

    @Test
    @DisplayName("Should convert URLMaterial to DTO")
    void testToDtoWithURLMaterial() {
        URLMaterial material = new URLMaterial(
            "123",
            "Test URL",
            "Test Description",
            "http://test.com"
        );

        MaterialDTO dto = MaterialDtoConverter.toDto(material);

        assertTrue(dto instanceof URLMaterialDTO);
        URLMaterialDTO urlDto = (URLMaterialDTO) dto;
        assertEquals("123", urlDto.getId());
        assertEquals("Test URL", urlDto.getTitle());
        assertEquals("Test Description", urlDto.getDescription());
        assertEquals("url", urlDto.getContentType());
        assertEquals("http://test.com", urlDto.getUrl());
    }

    @Test
    @DisplayName("Should convert PDFMaterial to main DTO")
    void testToDtoMainWithPDFMaterial() {
        PDFMaterial material = new PDFMaterial(
            "123",
            "Test PDF",
            "Test Description",
            "fileId123",
            "test.pdf",
            1024L
        );

        MaterialDTO dto = MaterialDtoConverter.toDtoMain(material);

        assertEquals("123", dto.getId());
        assertEquals("Test PDF", dto.getTitle());
        assertEquals("Test Description", dto.getDescription());
        assertEquals("pdf", dto.getContentType());
    }

    @Test
    @DisplayName("Should throw exception when converting null material type")
    void testToDtoMainWithNullType() {
        // Create a mock material that returns null content type
        PDFMaterial spyMaterial = new PDFMaterial(
            "123",
            "Test PDF",
            "Test Description",
            "fileId123",
            "test.pdf",
            1024L
        ) {
            @Override
            public String getContentType() {
                return null;
            }
        };

        assertThrows(IllegalArgumentException.class, () -> MaterialDtoConverter.toDtoMain(spyMaterial));
    }

    @Test
    @DisplayName("Should throw exception when conversion fails")
    void testToDtoWithFailingConversion() {
        // Create a mock material that throws exception on toDto
        PDFMaterial spyMaterial = new PDFMaterial(
            "123",
            "Test PDF",
            "Test Description",
            "fileId123",
            "test.pdf",
            1024L
        ) {
            @Override
            public MaterialDTO toDto() {
                throw new IllegalArgumentException("Test conversion failure");
            }
        };

        Exception exception = assertThrows(IllegalArgumentException.class, 
            () -> MaterialDtoConverter.toDto(spyMaterial));
        assertTrue(exception.getMessage().contains("Failed to convert material to DTO"));
    }
}