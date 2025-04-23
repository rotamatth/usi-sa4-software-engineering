package ch.usi.inf.bsc.sa4.lab02spring.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    // this field will be saved in MongoDB
    property = "type"
)
@JsonSubTypes({
  @JsonSubTypes.Type(value = PDFMaterial.class, name = "pdf"),
  @JsonSubTypes.Type(value = URLMaterial.class, name = "url"),
  @JsonSubTypes.Type(value = MDMaterial.class, name = "md")
})
/**
 * Material represents a learning material resource that contains a body of content.
 * It serves as a base class for specific material types like PDF, URL, and Markdown materials.
 * Inherits title and description from {@link Item}.
 */
@Document(collection = "materials")
public abstract class Material extends Item {

    /**
     * Constructor used by MongoDB when loading persisted materials.
     *
     * @param id the unique identifier of the material
     * @param title the title of the material
     * @param description the description of the material
     */
    @PersistenceConstructor
    protected Material(String id, String title, String description) {
        super(id, title, description, "icon_placeholder");
    }

    /**
     * Constructor for creating a new material (without a known ID).
     *
     * @param title the title of the material
     * @param description the description of the material
     */
    protected Material(String title, String description) {
        super(title, description, "icon_placeholder");
    }
}
