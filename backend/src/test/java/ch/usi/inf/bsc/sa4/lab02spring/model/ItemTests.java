package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Item Superclass Tests")
class ItemTests {

    // Concrete test subclass
    static class TestItem extends Item {
        public TestItem(String id, String title, String description, String icon) {
            super(id, title, description, icon);
        }

        public TestItem(String title, String description, String icon) {
            super(title, description, icon);
        }
    }

    @Test
    @DisplayName("Should construct Item with all fields including ID")
    void testFullConstructor() {
        TestItem item = new TestItem("id123", "Test Title", "Test Description", "test-icon.png");

        assertEquals("id123", item.getId());
        assertEquals("Test Title", item.getTitle());
        assertEquals("Test Description", item.getDescription());
        assertEquals("test-icon.png", item.getIcon());
    }

    @Test
    @DisplayName("Should construct Item without ID")
    void testConstructorWithoutId() {
        TestItem item = new TestItem("Title Only", "Just a desc", "icon.svg");

        assertNull(item.getId());
        assertEquals("Title Only", item.getTitle());
        assertEquals("Just a desc", item.getDescription());
        assertEquals("icon.svg", item.getIcon());
    }

    @Test
    @DisplayName("Should set and get all fields")
    void testSettersAndGetters() {
        TestItem item = new TestItem("Old Title", "Old Desc", "old-icon.png");
        item.setId("xyz789");
        item.setTitle("New Title");
        item.setDescription("New Description");
        item.setIcon("new-icon.png");

        assertEquals("xyz789", item.getId());
        assertEquals("New Title", item.getTitle());
        assertEquals("New Description", item.getDescription());
        assertEquals("new-icon.png", item.getIcon());
    }
}
