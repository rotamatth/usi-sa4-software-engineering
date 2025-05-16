package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateMultipleChoiceQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateShortAnswerQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateTrueFalseQuestionDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.*;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for managing questions in exercises, including adding new questions,
 * reordering questions, and deleting questions.
 */
@Service
public class QuestionService {

  /** Repository for managing exercise data persistence operations. */
  private final ExerciseRepository exerciseRepository;

  final AIService aiService;

  private final PromptTemplate variantPromptTemplate;
  private final ObjectMapper objectMapper;
  // * Logger for logging information and errors in case Ai fails. */
  private static final Logger log = LoggerFactory.getLogger(QuestionService.class);

  /**
   * Constructs a new QuestionService with the specified dependencies.
   *
   * @param exerciseRepository the repository for managing exercise data persistence operations
   * @param aiService AIService for AI operations
   * @param variantPromptTemplate the PromptTemplate for generating variants
   * @param objectMapper the ObjectMapper for JSON operations
   */
  @Autowired
  public QuestionService(
      ExerciseRepository exerciseRepository,
      AIService aiService,
      PromptTemplate variantPromptTemplate,
      ObjectMapper objectMapper) {
    this.exerciseRepository = exerciseRepository;
    this.aiService = aiService;
    this.variantPromptTemplate = variantPromptTemplate;
    this.objectMapper = objectMapper;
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
   * exercise does not exist, indexes are not, valid, or an exercise is not a draft, nothing
   * happens.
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
   * in the DB. If the exercise does not exist, questionIndex is not valid or exercise is not a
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
   * Generates a variant of a variable question in the exercise with the given id and question
   * index. The variant is generated using the AI service and is added to the exercise. If the
   * exercise does not exist, is not a draft, or the question index is invalid, nothing happens.
   *
   * @param exerciseId the id of the exercise to generate a variant for.
   * @param questionIndex the index of the question to generate a variant for.
   * @return an optional containing the generated variant if successful, an empty optional
   *     otherwise.
   */
  public Optional<VariableQuestion> generateVariant(String exerciseId, int questionIndex) {
    Optional<Exercise> exerciseOpt = exerciseRepository.findById(exerciseId);
    if (exerciseOpt.isEmpty() || !exerciseOpt.get().isDraft()) return Optional.empty();

    Exercise ex = exerciseOpt.get();
    if (questionIndex < 0 || questionIndex >= ex.getQuestions().size()) return Optional.empty();

    VariableQuestion baseVq = ex.getQuestions().get(questionIndex);

    List<String> existingVariants =
        ex.getQuestions().stream().map(q -> q.getOriginalVariant().getText()).toList();

    try {
      String json =
          aiService.generateVariantFromPrompt(
              baseVq.getOriginalVariant().getText(), existingVariants, variantPromptTemplate);

      AbstractQuestion<?, ?> newVariant =
          objectMapper.readValue(json, baseVq.getOriginalVariant().getClass());

      if (newVariant.getText() == null || newVariant.getText().isBlank()) return Optional.empty();

      boolean isDuplicate =
          existingVariants.stream().anyMatch(v -> v.equalsIgnoreCase(newVariant.getText().trim()));

      if (isDuplicate) return Optional.empty();

      VariableQuestion variant = new VariableQuestion(newVariant);
      ex.addQuestion(variant.getOriginalVariant());
      exerciseRepository.save(ex);
      return Optional.of(variant);

    } catch (Exception e) {
      log.error("AI failed to generate variant", e);
      return Optional.empty();
    }
  }
}
