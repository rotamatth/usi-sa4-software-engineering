package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.PDFMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.MDMaterialDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.URLMaterialDTO;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Criteria;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Material Model Tests")
class MaterialTests {

    @Test
    @DisplayName("Should construct PDFMaterial with all fields")
    void testPDFMaterialConstructor() {
        PDFMaterial pdfMaterial = new PDFMaterial(
            "123",
            "Intro to AI",
            "Lecture on basics of AI",
            "fileId123",
            "lecture.pdf",
            1024L
        );

        assertEquals("123", pdfMaterial.getId());
        assertEquals("Intro to AI", pdfMaterial.getTitle());
        assertEquals("Lecture on basics of AI", pdfMaterial.getDescription());
        assertEquals("fileId123", pdfMaterial.getFileId());
        assertEquals("lecture.pdf", pdfMaterial.getOriginalFilename());
        assertEquals(1024L, pdfMaterial.getFileSize());
        assertEquals("pdf", pdfMaterial.getContentType());
    }

    @Test
    @DisplayName("Should construct URLMaterial with all fields")
    void testURLMaterialConstructor() {
        URLMaterial urlMaterial = new URLMaterial(
            "123",
            "Intro to AI",
            "Lecture on basics of AI",
            "http://example.com/ai-lecture"
        );

        assertEquals("123", urlMaterial.getId());
        assertEquals("Intro to AI", urlMaterial.getTitle());
        assertEquals("Lecture on basics of AI", urlMaterial.getDescription());
        assertEquals("http://example.com/ai-lecture", urlMaterial.getUrl());
        assertEquals("url", urlMaterial.getContentType());
    }

    @Test
    @DisplayName("Should construct MDMaterial with all fields")
    void testMDMaterialConstructor() {
        MDMaterial mdMaterial = new MDMaterial(
            "123",
            "Intro to AI",
            "Lecture on basics of AI",
            "fileId123",
            "lecture.md"
        );

        assertEquals("123", mdMaterial.getId());
        assertEquals("Intro to AI", mdMaterial.getTitle());
        assertEquals("Lecture on basics of AI", mdMaterial.getDescription());
        assertEquals("fileId123", mdMaterial.getFileId());
        assertEquals("lecture.md", mdMaterial.getOriginalFilename());
        assertEquals("md", mdMaterial.getContentType());
    }

    @Test
    @DisplayName("Should delete file for PDFMaterial")
    void testPDFMaterialDeleteFile() {
        GridFsTemplate gridFsTemplate = mock(GridFsTemplate.class);
        String validObjectId = "507f1f77bcf86cd799439011";
        PDFMaterial pdfMaterial = new PDFMaterial(
            "123",
            "Intro to AI",
            "Lecture on basics of AI",
            validObjectId,
            "lecture.pdf",
            1024L
        );

        pdfMaterial.deleteFile(gridFsTemplate);

        verify(gridFsTemplate, times(1)).delete(new Query(
            Criteria.where("_id").is(new ObjectId(validObjectId))
        ));
    }

    @Test
    @DisplayName("Should delete file for MDMaterial")
    void testMDMaterialDeleteFile() {
        GridFsTemplate gridFsTemplate = mock(GridFsTemplate.class);
        String validObjectId = "507f1f77bcf86cd799439011";
        MDMaterial mdMaterial = new MDMaterial(
            "123",
            "Intro to AI",
            "Lecture on basics of AI",
            validObjectId,
            "lecture.md"
        );

        mdMaterial.deleteFile(gridFsTemplate);

        verify(gridFsTemplate, times(1)).delete(new Query(
            Criteria.where("_id").is(new ObjectId(validObjectId))
        ));
    }

    @Test
    @DisplayName("Should throw exception when deleting file for URLMaterial")
    void testURLMaterialDeleteFile() {
        GridFsTemplate gridFsTemplate = mock(GridFsTemplate.class);
        URLMaterial urlMaterial = new URLMaterial(
            "123",
            "Intro to AI",
            "Lecture on basics of AI",
            "http://example.com/ai-lecture"
        );

        UnsupportedOperationException exception = assertThrows(
            UnsupportedOperationException.class,
            () -> urlMaterial.deleteFile(gridFsTemplate)
        );

        assertEquals("This material does not have a file to be deleted", exception.getMessage());
    }

    @Test
    @DisplayName("Should convert PDFMaterial to DTO")
    void testPDFMaterialToDto() {
        PDFMaterial pdfMaterial = new PDFMaterial(
            "123",
            "Intro to AI",
            "Lecture on basics of AI",
            "fileId123",
            "lecture.pdf",
            1024L
        );

        MaterialDTO dto = pdfMaterial.toDto();

        assertTrue(dto instanceof PDFMaterialDTO);
        PDFMaterialDTO pdfDto = (PDFMaterialDTO) dto;
        assertEquals("123", pdfDto.getId());
        assertEquals("Intro to AI", pdfDto.getTitle());
        assertEquals("Lecture on basics of AI", pdfDto.getDescription());
        assertEquals("pdf", pdfDto.getContentType());
        assertEquals("fileId123", pdfDto.getFileId());
        assertEquals("lecture.pdf", pdfDto.getOriginalFilename());
        assertEquals(1024L, pdfDto.getFileSize());
    }

    @Test
    @DisplayName("Should convert MDMaterial to DTO")
    void testMDMaterialToDto() {
        MDMaterial mdMaterial = new MDMaterial(
            "123",
            "Intro to AI",
            "Lecture on basics of AI",
            "fileId123",
            "lecture.md"
        );

        MaterialDTO dto = mdMaterial.toDto();

        assertTrue(dto instanceof MDMaterialDTO);
        MDMaterialDTO mdDto = (MDMaterialDTO) dto;
        assertEquals("123", mdDto.getId());
        assertEquals("Intro to AI", mdDto.getTitle());
        assertEquals("Lecture on basics of AI", mdDto.getDescription());
        assertEquals("md", mdDto.getContentType());
        assertEquals("fileId123", mdDto.getFileId());
        assertEquals("lecture.md", mdDto.getOriginalFilename());
    }

    @Test
    @DisplayName("Should convert URLMaterial to DTO")
    void testURLMaterialToDto() {
        URLMaterial urlMaterial = new URLMaterial(
            "123",
            "Intro to AI",
            "Lecture on basics of AI",
            "http://example.com/ai-lecture"
        );

        MaterialDTO dto = urlMaterial.toDto();

        assertTrue(dto instanceof URLMaterialDTO);
        URLMaterialDTO urlDto = (URLMaterialDTO) dto;
        assertEquals("123", urlDto.getId());
        assertEquals("Intro to AI", urlDto.getTitle());
        assertEquals("Lecture on basics of AI", urlDto.getDescription());
        assertEquals("url", urlDto.getContentType());
        assertEquals("http://example.com/ai-lecture", urlDto.getUrl());
    }
}
