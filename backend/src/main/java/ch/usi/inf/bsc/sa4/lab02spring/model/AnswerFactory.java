package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AnswerDTO;

import java.util.List;

import static ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType.TRUE_FALSE;
import static ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType.SHORT_ANSWER;
import static ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType.MULTIPLE_CHOICE;

/**
 * Factory class for creating Answer objects based on the provided AnswerDTO.
 */
public class AnswerFactory {

    /**
     * Creates an Answer object based on the provided AnswerDTO.
     *
     * @param answerDTO the AnswerDTO to convert
     * @return the corresponding Answer object
     * @throws IllegalArgumentException if the answer type is unknown
     */
    public static Answer createAnswer(AnswerDTO answerDTO) {
        if (answerDTO.questionType() == TRUE_FALSE) {
            return new TrueFalseAnswer((Boolean) answerDTO.frontendValue());
        } else if (answerDTO.questionType() == SHORT_ANSWER) {
            return new ShortAnswer((String) answerDTO.frontendValue());
        } else if (answerDTO.questionType() == MULTIPLE_CHOICE) {
            return new MultipleChoiceAnswer((List<Integer>) answerDTO.frontendValue());
        } else {
            throw new IllegalArgumentException("Unknown answer type: " + answerDTO.questionType());
        }
    }
}
