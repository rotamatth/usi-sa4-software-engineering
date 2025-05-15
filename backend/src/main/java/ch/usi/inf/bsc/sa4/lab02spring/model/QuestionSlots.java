package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import java.util.List;
import java.util.Random;

/**
 * Slot grouping interchangeable question variants.
 */
@Document(collection = "questionSlots")
public class QuestionSlots {

    @Id
    private String id;

    @DBRef
    private List<AbstractQuestion<?, ?>> variants;

    public QuestionSlots() { }

    public QuestionSlots(List<AbstractQuestion<?, ?>> variants) {
        this.variants = variants;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<AbstractQuestion<?, ?>> getVariants() {
        return variants;
    }

    public void setVariants(List<AbstractQuestion<?, ?>> variants) {
        this.variants = variants;
    }

    /**
     * Pick one variant at random at runtime.
     */
    public AbstractQuestion<?, ?> getSelectedVariant() {
        if (variants == null || variants.isEmpty()) return null;
        return variants.get(new Random().nextInt(variants.size()));
    }
}