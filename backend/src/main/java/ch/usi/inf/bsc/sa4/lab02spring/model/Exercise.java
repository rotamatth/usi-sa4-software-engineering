package ch.usi.inf.bsc.sa4.lab02spring.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents an exercise composed of multiple question slots (each slot may have multiple variants).
 */
@Document(collection = "exercises")
public class Exercise extends Item {

    @Id
    private String id;

    private String topicid;
    private boolean draft;
    private ExerciseStatistic statistics;

    /**
     * New slots-based field: each slot contains interchangeable question variants.
     */
    @DBRef
    private List<QuestionSlots> questionSlots;

    @PersistenceConstructor
    public Exercise(
            String id,
            String topicid,
            String title,
            String description,
            String icon,
            List<QuestionSlots> questionSlots,
            ExerciseStatistic statistics,
            boolean draft) {
        super(id, title, description, icon);
        this.topicid = topicid;
        this.questionSlots = new ArrayList<>(questionSlots);
        this.statistics = statistics;
        this.draft = draft;
    }

    /** Constructor for creating a new Exercise */
    public Exercise(
            String title,
            String description,
            String icon,
            List<QuestionSlots> questionSlots,
            ExerciseStatistic statistics) {
        super(title, description, icon);
        this.topicid = null;
        this.questionSlots = new ArrayList<>(questionSlots);
        this.statistics = statistics;
        this.draft = true;
    }

    public String getId() {
        return id;
    }

    public String getTopicid() {
        return topicid;
    }

    public void setTopicid(String topicid) {
        this.topicid = topicid;
    }

    public boolean isDraft() {
        return draft;
    }

    public ExerciseStatistic getStatistics() {
        return statistics;
    }

    public void setStatistics(ExerciseStatistic statistics) {
        this.statistics = statistics;
    }

    public void closeDraftMode() {
        this.draft = false;
    }

    /** Getter for the slots structure */
    public List<QuestionSlots> getQuestionSlots() {
        return new ArrayList<>(questionSlots);
    }

    public void setQuestionSlots(List<QuestionSlots> questionSlots) {
        this.questionSlots = new ArrayList<>(questionSlots);
    }

    /**
     * Legacy JSON property "questions" for backward compatibility.
     * Returns one randomly selected variant per slot.
     */
    @JsonProperty("questions")
    public List<AbstractQuestion> getFlattenedQuestions() {
        if (questionSlots == null) {
            return List.of();
        }
        return questionSlots.stream()
                .map(QuestionSlots::getSelectedVariant)
                .filter(q -> q != null)
                .collect(Collectors.toList());
    }

  public List<AbstractQuestion> getQuestions() {

        //to implement
  }

  // Remove or refactor any direct uses of the old `questions` field—logic should now
    // iterate over getFlattenedQuestions() if needed.
}
