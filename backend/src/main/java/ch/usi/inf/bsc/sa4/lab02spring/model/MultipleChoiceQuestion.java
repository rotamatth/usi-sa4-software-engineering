package ch.usi.inf.bsc.sa4.lab02spring.model;

import java.util.List;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "questions")
public class MultipleChoiceQuestion extends Question {

    private List<String> options;         // E.g., ["A) Java", "B) Python", "C) C#", "D) JavaScript"]
    private List<Integer> correctIndices; // Indices of the correct options

    @PersistenceConstructor
    public MultipleChoiceQuestion(String id, String text, List<String> options, List<Integer> correctIndices) {
        super(id, text);
        this.options = options;
        this.correctIndices = correctIndices;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public List<Integer> getCorrectIndices() {
        return correctIndices;
    }

    public void setCorrectIndices(List<Integer> correctIndices) {
        this.correctIndices = correctIndices;
    }

    @Override
    public boolean checkAnswer(Object studentAnswer) {return false;}
}

