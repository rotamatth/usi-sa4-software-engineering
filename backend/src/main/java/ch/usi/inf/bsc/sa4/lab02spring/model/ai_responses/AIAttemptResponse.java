package ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * One AI-generated hint or grading feedback, tied to a specific question variant and error.
 */
@Document(collection = "aiResponses")
@CompoundIndex(def = "{'variantQuestionId':1,'errorSignature':1,'isPublic':1}")
public class AIAttemptResponse extends AIResponse {

    // ─── Story-6 linkage fields ─────────────────────────────────────────
    @Id
    private String id;

    private String variantQuestionId;
    private String errorSignature;
    private String authorType;

    private String attemptId;
    private int index;
    private String comment;

    /**
     * Default constructor for Spring Data –
     * delegates to AIResponse(String) so we never need super().
     */
    public AIAttemptResponse() {
        super("");                // calls the single-arg AIResponse(String) ctor
        setPublished(false);      // initialize published flag
    }

    /**
     * Convenience ctor: feedback text is the "response" for AIResponse.
     */
    public AIAttemptResponse(
            String variantQuestionId,
            String errorSignature,
            boolean isPublic,
            String feedback,
            String authorType,
            String attemptId,
            int index,
            String comment
    ) {
        super(feedback);          // initialize the base response text
        setPublished(isPublic);   // mirror your isPublic flag
        this.variantQuestionId = variantQuestionId;
        this.errorSignature    = errorSignature;
        this.authorType        = authorType;
        this.attemptId         = attemptId;
        this.index             = index;
        this.comment           = comment;
    }

    // ─── Getters & setters ───────────────────────────────────────────

    @Override
    public String getId() {
        return id;
    }
    @Override
    public void setId(String id) {
        this.id = id;
    }

    public String getVariantQuestionId() { return variantQuestionId; }
    public void   setVariantQuestionId(String v) { this.variantQuestionId = v; }

    public String getErrorSignature() { return errorSignature; }
    public void   setErrorSignature(String s) { this.errorSignature = s; }

    public String getAuthorType() { return authorType; }
    public void   setAuthorType(String a) { this.authorType = a; }

    public String getAttemptId() { return attemptId; }
    public void   setAttemptId(String a) { this.attemptId = a; }

    public int    getIndex() { return index; }
    public void   setIndex(int i) { this.index = i; }

    public String getComment() { return comment; }
    public void   setComment(String c) { this.comment = c; }
}