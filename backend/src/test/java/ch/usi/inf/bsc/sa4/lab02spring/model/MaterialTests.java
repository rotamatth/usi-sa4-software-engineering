package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Material Model Tests")
class MaterialTests {

    @Test
    @DisplayName("Should construct Material with all fields")
    void testFullConstructor() {
        Material material = new Material("123", "Intro to AI", "Lecture on basics of AI", "Video content");

        assertEquals("123", material.getId());
        assertEquals("Intro to AI", material.getTitle());
        assertEquals("Lecture on basics of AI", material.getDescription());
        assertEquals("Video content", material.getContent());
    }

    @Test
    @DisplayName("Should construct Material without ID")
    void testConstructorWithoutId() {
        Material material = new Material("Intro to ML", "Lecture on ML", "Slides PDF");

        assertNull(material.getId()); // ID is set by MongoDB or manually
        assertEquals("Intro to ML", material.getTitle());
        assertEquals("Lecture on ML", material.getDescription());
        assertEquals("Slides PDF", material.getContent());
    }

    @Test
    @DisplayName("Should get and set content")
    void testContentGetterSetter() {
        Material material = new Material("Title", "Desc", "Initial content");

        assertEquals("Initial content", material.getContent());

        material.setContent("Updated content");
        assertEquals("Updated content", material.getContent());
    }

    @Test
    @DisplayName("Should inherit fields from Item")
    void testInheritedFields() {
        Material material = new Material("Title", "Description", "Content");

        material.setId("abc123");
        assertEquals("abc123", material.getId());
        assertEquals("Title", material.getTitle());
        assertEquals("Description", material.getDescription());

        material.setTitle("New Title");
        material.setDescription("New Description");

        assertEquals("New Title", material.getTitle());
        assertEquals("New Description", material.getDescription());
    }
}
