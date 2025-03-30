package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Question;
import ch.usi.inf.bsc.sa4.lab02spring.model.TrueFalseQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;

public record TrueFalseQuestionDTO(String id, String text, QuestionType questionType) {

    public TrueFalseQuestionDTO(TrueFalseQuestion trueFalseQuestion) {
        this(trueFalseQuestion.getId(), trueFalseQuestion.getText(), trueFalseQuestion.getQuestionType());
    }
}
