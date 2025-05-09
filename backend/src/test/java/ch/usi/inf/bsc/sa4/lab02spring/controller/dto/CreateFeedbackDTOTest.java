package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CreateFeedbackDTOTest {

    @Test
    void testCreateFeedbackDTO() {
        // Test normal case
        String feedback = "This is a test feedback";
        CreateFeedbackDTO dto = new CreateFeedbackDTO(feedback);
        assertEquals(feedback, dto.feedback());

        // Test empty string
        CreateFeedbackDTO emptyDto = new CreateFeedbackDTO("");
        assertEquals("", emptyDto.feedback());

        // Test null value
        CreateFeedbackDTO nullDto = new CreateFeedbackDTO(null);
        assertNull(nullDto.feedback());
    }

    @Test
    void testEqualsAndHashCode() {
        CreateFeedbackDTO dto1 = new CreateFeedbackDTO("Test feedback");
        CreateFeedbackDTO dto2 = new CreateFeedbackDTO("Test feedback");
        CreateFeedbackDTO dto3 = new CreateFeedbackDTO("Different feedback");

        // Test equality
        assertEquals(dto1, dto2);
        assertNotEquals(dto1, dto3);

        // Test hash code
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertNotEquals(dto1.hashCode(), dto3.hashCode());
    }

    @Test
    void testToString() {
        CreateFeedbackDTO dto = new CreateFeedbackDTO("Test feedback");
        String toString = dto.toString();
        
        assertTrue(toString.contains("Test feedback"));
        assertTrue(toString.contains("CreateFeedbackDTO"));
    }
} 