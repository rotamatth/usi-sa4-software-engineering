package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;

/**
 * Represents one student’s submission for an exercise.
 * – Legacy fields for answers & correctness
 * – selectedVariants for Story 6
 * – aiResponses for Stories 5 & 7
 */
@Document(collection = "attempts")
public class Attempt {

    @Id
    private String id;

    private String userid;
    private String exerciseid;

    // legacy
    private List<String> answers = new ArrayList<>();
    private List<Boolean> checkedAnswers = new ArrayList<>();
    private boolean successful;
    private String feedback;

    // story 6
    private Map<String, String> selectedVariants = new HashMap<>();

    // story 5/7
    private List<AIResponse> aiResponses = new ArrayList<>();

    public Attempt() { /* for Spring Data */ }

    /** Legacy ctor used by AttemptService#createAttempt */
    public Attempt(String userid, String exerciseid, List<String> answers) {
        this.userid     = userid;
        this.exerciseid = exerciseid;
        this.answers    = answers != null ? new ArrayList<>(answers) : new ArrayList<>();
    }

    // ─── Getters / Setters ─────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserid() { return userid; }
    public void setUserid(String u) { this.userid = u; }

    public String getExerciseid() { return exerciseid; }
    public void setExerciseid(String e) { this.exerciseid = e; }

    public List<String> getAnswers() { return answers; }
    public void setAnswers(List<String> a) { this.answers = a; }

    public List<Boolean> getCheckedAnswers() { return checkedAnswers; }
    public void setCheckedAnswers(List<Boolean> c) { this.checkedAnswers = c; }

    public boolean isSuccessful() { return successful; }
    public void setSuccessful(boolean s) { this.successful = s; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public Map<String, String> getSelectedVariants() { return selectedVariants; }
    public void setSelectedVariants(Map<String, String> m) {
        this.selectedVariants = (m != null ? m : new HashMap<>());
    }

    public List<AIResponse> getAiResponses() { return aiResponses; }
    public void setAiResponses(List<AIResponse> list) {
        this.aiResponses = (list != null ? list : new ArrayList<>());
    }
}