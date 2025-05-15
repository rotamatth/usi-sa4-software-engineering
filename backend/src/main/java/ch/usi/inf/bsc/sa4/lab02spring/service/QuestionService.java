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
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.ai.openai.OpenAiChatClient;
import org.springframework.ai.openai.chat.ChatCompletionRequest;
import org.springframework.ai.prompt.PromptTemplate;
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

  private final OpenAiChatClient ai;
  private final PromptTemplate variantPromptTemplate;
  private final ObjectMapper mapper;

  /**
   * Constructs a new QuestionService with the specified dependencies.
   *
   * @param exerciseRepository the repository for managing exercise data persistence operations
   * @param ai the OpenAiChatClient for AI operations
   * @param variantPromptTemplate the prompt template for generating variants
   * @param mapper the ObjectMapper for JSON serialization/deserialization
   */
  @Autowired
  public QuestionService(
      ExerciseRepository exerciseRepository,
      OpenAiChatClient ai,
      PromptTemplate variantPromptTemplate,
      ObjectMapper mapper) {
    this.exerciseRepository = exerciseRepository;
    this.ai = ai;
    this.variantPromptTemplate = variantPromptTemplate;
    this.mapper = mapper;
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
   * Generates a new variant of a variable question using an AI model. The new variant is added to
   * the exercise and persisted in the database.
   *
   * @param exerciseId the ID of the exercise containing the question
   * @param questionIndex the index of the question to generate a variant for
   * @return an Optional containing the generated VariableQuestion if successful, or an empty
   *     Optional if the exercise is not found or not in draft mode
   */
  public Optional<VariableQuestion> generateVariant(String exerciseId, int questionIndex) {
    return exerciseRepository
        .findById(exerciseId)
        .filter(Exercise::isDraft)
        .flatMap(
            ex -> {
              if (questionIndex < 0 || questionIndex >= ex.getQuestions().size()) {
                return Optional.empty();
              }
              VariableQuestion baseVq = ex.getQuestions().get(questionIndex);
              // serialize base question
              String questionJson;
              try {
                questionJson = mapper.writeValueAsString(baseVq.getOriginalVariant());
              } catch (JsonProcessingException e) {
                throw new IllegalStateException("Failed to serialize base question", e);
              }
              // build existing‐variants JSON array
              String existing =
                  ex.getQuestions().stream()
                      .map(vq -> vq.getOriginalVariant().getText())
                      .map(t -> "\"" + t.replace("\"", "\\\"") + "\"")
                      .collect(Collectors.joining(",", "[", "]"));
              // call LLM
              ChatCompletionRequest req =
                  ChatCompletionRequest.builder()
                      .model("vicuna-13b") // or your Ollama model
                      .messages(
                          variantPromptTemplate.createMessages(
                              Map.of(
                                  "questionText", questionJson,
                                  "existingVariants", existing)))
                      .temperature(0.7)
                      .build();
              String aiContent = ai.chatCompletion(req).choices().get(0).message().content();
              // parse into same subtype
              AbstractQuestion<?, ?> parsed;
              try {
                parsed = mapper.readValue(aiContent, baseVq.getOriginalVariant().getClass());
              } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Invalid AI response JSON", e);
              }
              // validation
              if (parsed.getText() == null || parsed.getText().isBlank()) {
                throw new IllegalStateException("AI returned empty text");
              }
              boolean dup =
                  ex.getQuestions().stream()
                      .anyMatch(
                          vq ->
                              vq.getOriginalVariant()
                                  .getText()
                                  .equalsIgnoreCase(parsed.getText().trim()));
              if (dup) {
                throw new IllegalStateException("Duplicate variant");
              }
              VariableQuestion newV = new VariableQuestion(parsed);
              ex.getQuestions().add(newV);
              exerciseRepository.save(ex);
              return Optional.of(newV);
            });
  }
}
