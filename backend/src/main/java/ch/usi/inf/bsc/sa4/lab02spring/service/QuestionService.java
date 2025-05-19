package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMultipleChoiceQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateShortAnswerQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTrueFalseQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.MultipleChoiceQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.ShortQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.TrueFalseQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.VariableQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for managing questions in exercises, including adding new questions,
 * reordering questions, and deleting questions.
 */
@Service
public class QuestionService {
  /** Constant values for parsing JSON responses. */
  private static final int END_OF_PROMPT = 3;

  /** Constant value for the start of the prompt in JSON responses. */
  private static final int START_OF_PROMPT = 8;

  /** Repository for managing exercise data persistence operations. */
  private final ExerciseRepository exerciseRepository;

  /** Service for interacting with AI functionalities. */
  private final AIService aiService;

  /**
   * Constructs a new QuestionService with the specified dependencies.
   *
   * @param exerciseRepository the repository for managing exercise data persistence operations
   */
  @Autowired
  public QuestionService(ExerciseRepository exerciseRepository, AIService aiService) {
    this.exerciseRepository = exerciseRepository;
    this.aiService = aiService;
  }

  /**
   * Adds a true/false question to the exercise with the given ID and persists the change in the DB.
   * The question will only be added if the exercise exists and is in draft mode.
   *
   * @param eid the ID of the exercise to which the question should be added
   * @param createTrueFalseQuestionDTO the DTO containing the question text and correct answer
   * @return an Optional containing the modified exercise if the question is successfully added, or
   *     an empty Optional otherwise
   * @spec.modifies the exercise with the given ID in the system
   */
  public Optional<Exercise> addTrueFalseQuestion(
      String eid, CreateTrueFalseQuestionDTO createTrueFalseQuestionDTO) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);
    Optional<Exercise> result = Optional.empty();

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();

      final String text = createTrueFalseQuestionDTO.text();
      final boolean correctAnswerValue = createTrueFalseQuestionDTO.correctAnswerValue();
      final TrueFalseQuestion newQuestion = new TrueFalseQuestion(text, correctAnswerValue);
      final Integer questionIndexForVariant = createTrueFalseQuestionDTO.questionIndexForVariant();

      if (questionIndexForVariant != null) {
        final boolean success = exercise.addVariant(newQuestion, questionIndexForVariant);
        if (success) {
          result = Optional.of(this.exerciseRepository.save(exercise));
        }
      } else {
        exercise.addQuestion(newQuestion);
        result = Optional.of(this.exerciseRepository.save(exercise));
      }
    }

    return result;
  }

  /**
   * Adds a short answer question to the exercise with the given id and persists the change in the
   * DB. If the exercise does not exist, exercise is not a draft, nothing happens.
   *
   * @param eid the id of the exercise to add the question to.
   * @param createShortAnswerQuestionDTO the DTO containing the data for the new question.
   * @return an optional containing the modified exercise if the question has been added, an empty
   *     optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> addShortAnswerQuestion(
      String eid, CreateShortAnswerQuestionDTO createShortAnswerQuestionDTO) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);
    Optional<Exercise> result = Optional.empty();

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();

      final String text = createShortAnswerQuestionDTO.text();
      final String correctAnswerValue = createShortAnswerQuestionDTO.requiredKeywords();
      final ShortQuestion newQuestion = new ShortQuestion(text, correctAnswerValue);

      final Integer questionIndexForVariant =
          createShortAnswerQuestionDTO.questionIndexForVariant();

      if (questionIndexForVariant != null) {
        final boolean success = exercise.addVariant(newQuestion, questionIndexForVariant);
        if (success) {
          result = Optional.of(this.exerciseRepository.save(exercise));
        }
      } else {
        exercise.addQuestion(newQuestion);
        result = Optional.of(this.exerciseRepository.save(exercise));
      }
    }

    return result;
  }

  /**
   * Adds multiple choice question to the exercise with the given id and persists the change in the
   * DB. If the exercise does not exist, the exercise is not a draft or submitted data is
   * inconsistent (correctOptions are not valid indices for options), nothing happens.
   *
   * @param eid the id of the exercise to add the question to.
   * @param createMultipleChoiceQuestionDTO the DTO containing the data for the new question.
   * @return an optional containing the modified exercise if the question has been added, an empty
   *     optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> addMultipleChoiceQuestion(
      String eid, CreateMultipleChoiceQuestionDTO createMultipleChoiceQuestionDTO) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);
    Optional<Exercise> result = Optional.empty();

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();

      final List<String> options = createMultipleChoiceQuestionDTO.options();
      final Set<Integer> correctOptions = createMultipleChoiceQuestionDTO.correctOptions();

      for (final Integer i : correctOptions) {
        if (i < 0 || i >= options.size()) {
          return Optional.empty();
        }
      }

      final String text = createMultipleChoiceQuestionDTO.text();
      final MultipleChoiceQuestion newQuestion =
          new MultipleChoiceQuestion(text, options, correctOptions);

      final Integer questionIndexForVariant =
          createMultipleChoiceQuestionDTO.questionIndexForVariant();

      if (questionIndexForVariant != null) {
        final boolean success = exercise.addVariant(newQuestion, questionIndexForVariant);
        if (success) {
          result = Optional.of(this.exerciseRepository.save(exercise));
        }
      } else {
        exercise.addQuestion(newQuestion);
        result = Optional.of(this.exerciseRepository.save(exercise));
      }
    }

    return result;
  }

  /**
   * Swaps two questions in the exercise with the given id and persists the change in the DB. If the
   * exercise does not exist, indexes are not valid or exercise is not a draft, nothing happens.
   *
   * @param id the id of the exercise to swap questions for.
   * @param first the index of the first question to swap.
   * @param second the index of the second question to swap.
   * @return an optional containing the modified exercise if it exists and the indices are valid, an
   *     empty optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> swapQuestions(String id, Integer first, Integer second) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(id);

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      if (exercise.isValidQuestionIndex(first) && exercise.isValidQuestionIndex(second)) {
        exercise.swapQuestions(first, second);
        return Optional.of(this.exerciseRepository.save(exercise));
      } else {
        return Optional.empty();
      }
    } else {
      return Optional.empty();
    }
  }

  /**
   * Deletes a question at questionIndex from the exercise with the given id and persists the change
   * in the DB. If the exercise does not exist, questionIndex is not valid, or exercise is not a
   * draft, nothing happens. If variantIndex is provided, the variant at that index will be deleted
   * instead of the whole question.
   *
   * @param id the id of the exercise to delete the question from.
   * @param questionIndex the index of the question to delete.
   * @param variantIndex the index of the variant to delete (optional).
   * @return an optional containing the exercise with the question removed if it exists, an empty
   *     optional otherwise.
   */
  public Optional<Exercise> deleteQuestion(String id, int questionIndex, Integer variantIndex) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(id);
    Optional<Exercise> result = Optional.empty();

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      if (exercise.isValidQuestionIndex(questionIndex)) {
        if (variantIndex != null) {
          if (exercise.canRemoveVariant(questionIndex, variantIndex)) {
            exercise.removeVariant(questionIndex, variantIndex);
            result = Optional.of(this.exerciseRepository.save(exercise));
          }
        } else {
          exercise.deleteQuestion(questionIndex);
          result = Optional.of(this.exerciseRepository.save(exercise));
        }
      }
    }

    return result;
  }

  /**
   * Sets the common text for a question at questionIndex in the exercise with the given id and
   * persists the change in the DB. If the exercise does not exist, questionIndex is not valid or
   * the exercise is not a draft, nothing happens.
   *
   * @param eid the id of the exercise to set the common text for.
   * @param questionIndex the index of the question to set the common text for.
   * @param commonText the common text to set.
   * @return an optional containing the modified exercise if it exists and the index is valid, an
   *     empty optional otherwise.
   * @spec.modifies the exercise with the given id in the system
   */
  public Optional<Exercise> setCommonText(String eid, int questionIndex, String commonText) {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eid);
    Optional<Exercise> result = Optional.empty();

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      if (exercise.isValidQuestionIndex(questionIndex)) {
        exercise.setCommonText(questionIndex, commonText);
        result = Optional.of(this.exerciseRepository.save(exercise));
      }
    }

    return result;
  }

  /**
   * Generates a new variant of a question based on the provided prompt and existing variants.
   *
   * @param eId the id of the exercise to generate a variant for.
   * @param index the index of the question to generate a variant for.
   * @return an optional containing the generated variant as a string
   */
  public Optional<VariableQuestion> generateVariant(String eId, int index) throws Exception {
    final Optional<Exercise> exerciseOpt = this.exerciseRepository.findById(eId);
    Optional<AbstractQuestion> result = Optional.empty();

    if (exerciseOpt.isPresent() && exerciseOpt.get().isDraft()) {
      final Exercise exercise = exerciseOpt.get();
      final VariableQuestion question = exercise.getQuestions().get(index);
      final QuestionType questionType = question.getQuestionType();
      final String commonText = question.getCommonText();
      final List<String> existingVariants =
          question.getAllVariants().stream().map(AbstractQuestion::getText).toList();
      switch (questionType) {
        case TRUE_FALSE -> {
          final String prompt =
              """
                        You are an expert True/False question‐writer. %n
                         Given the common text (stem) of a statement %n
                        and its existing variants, generate ONE new statement variant %n
                        related to the common text and other variants. %n
                        Return output strictly as JSON: %n
                        {
                          "text": "...",
                          "correctAnswerValue": true|false
                        } %n
                        Common text: {{%s}} %n
                        Existing variants: {{%s}} %n
                      """
                  .formatted(commonText, String.join(", ", existingVariants));
          final String generatedQuestion = aiService.questionAnswer(prompt);
          final AbstractQuestion newVariant = parseQuestion(generatedQuestion, questionType);
          result = Optional.of(newVariant);
        }
        case SHORT_ANSWER -> {
          final String prompt =
              """
                            You are an expert short-answer question-writer. %n
                            Given the common text (stem) of a question %n
                            and its existing variants, generate ONE new variant %n
                            (rephrase the question) on the same topic.%n
                            Return output strictly as JSON:%n
                            {
                            "text": "...",
                            "correctAnswerValue": "A concise one-sentence answer here."
                            }%n
                            Common text: {{%s}} %n
                            Existing variants: {{%s}} %n
                        """
                  .formatted(commonText, String.join(", ", existingVariants));
          final String generatedQuestion = aiService.questionAnswer(prompt);
          final AbstractQuestion newVariant = parseQuestion(generatedQuestion, questionType);
          result = Optional.of(newVariant);
        }
        case MULTIPLE_CHOICE -> {
          final String prompt =
              """
                            You are an expert multiple-choice question-writer. %n
                            Given the common text (stem) of a question %n
                            and its existing variants, generate ONE new variant %n
                            (rephrase the question) on the same topic. %n
                            Replace "A", "B", "C", "D" with the actual new options. %n
                            Keep "1" "2" "3" "4" just for the correct option found in options. %n
                            Each number corresponds to the index of the correct option starting from 1. %n
                            Return output strictly as JSON: %n
                            {
                              "text": "...",
                              "options": ["A", "B", "C", "D"],
                              "correctAnswerValue": [1, 2, 3, 4]
                            }
                            Common text: {{%s}}
                            Existing variants: {{%s}}
                        """
                  .formatted(commonText, String.join(", ", existingVariants));
          final String generatedQuestion = aiService.questionAnswer(prompt);
          final AbstractQuestion newVariant = parseQuestion(generatedQuestion, questionType);
          result = Optional.of(newVariant);
        }
      }
    } else {
      throw new IllegalArgumentException("Exercise not found or not in draft mode");
    }

    if (result.isPresent()) {
      exerciseOpt.get().addVariant(result.get(), index);
      return Optional.of(exerciseOpt.get().getQuestions().get(index));
    }
    return Optional.empty();
  }

  /**
   * Parses a JSON response string into an AbstractQuestion object based on the specified question
   * type.
   *
   * @param jsonResponse the JSON response string to parse
   * @param questionType the type of question to parse
   * @return the parsed AbstractQuestion object
   * @throws Exception if parsing fails
   */
  public AbstractQuestion parseQuestion(String jsonResponse, QuestionType questionType)
      throws Exception {
    final ObjectMapper objectMapper = new ObjectMapper();
    if (jsonResponse.startsWith("```json\n")) {
      jsonResponse = jsonResponse.substring(START_OF_PROMPT);
    }

    if (jsonResponse.endsWith("```")) {
      jsonResponse = jsonResponse.substring(0, jsonResponse.length() - END_OF_PROMPT);
    }
    switch (questionType) {
      case TRUE_FALSE -> {
        return objectMapper.readValue(jsonResponse, TrueFalseQuestion.class);
      }
      case SHORT_ANSWER -> {
        return objectMapper.readValue(jsonResponse, ShortQuestion.class);
      }
      case MULTIPLE_CHOICE -> {
        return objectMapper.readValue(jsonResponse, MultipleChoiceQuestion.class);
      }
      default -> throw new IllegalArgumentException("Unsupported question type: " + questionType);
    }
  }
}
