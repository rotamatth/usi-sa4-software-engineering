package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "materials")
public class Material extends Item {
    private String content; // to be determined how to implement different types of material contents

    @PersistenceConstructor
    public Material(String id, String title, String description, String content) {
        super(id, title, description, "");
        this.content = content;
    }

    public Material(String title, String description, String content) {
        super(title, description, "");
        this.content = content;
    }

    /**
     * @return content of the material
     */
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
