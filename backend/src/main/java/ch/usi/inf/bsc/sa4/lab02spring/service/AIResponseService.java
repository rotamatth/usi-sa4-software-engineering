package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.FileAIPromptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.Answer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.CheckedAnswer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.MultipleChoiceAnswer;
import ch.usi.inf.bsc.sa4.lab02spring.model.MultipleChoiceQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.ShortAnswer;
import ch.usi.inf.bsc.sa4.lab02spring.model.ShortQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.TrueFalseAnswer;
import ch.usi.inf.bsc.sa4.lab02spring.model.TrueFalseQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.VariableQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AIResponseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;

/**
 * The AIResponseService class is responsible for managing AI responses. It interacts with the
 * database to create, retrieve, and manage AI responses.
 *
 * <p>This class uses the AIService to generate answers to questions and the AIResponseRepository to
 * persist the responses in the database.
 */
@Service
public class AIResponseService {

  /** Error message for when an AIResponse is not found. */
  private static final String AI_RESPONSE_NOT_FOUND =
      "AIResponse has not been found with this id: ";

  /** Logger for the AIResponseService class. */
  private static final Logger LOGGER = LoggerFactory.getLogger(AIResponseService.class);

  /** Repository for AI responses. */
  private final AIResponseRepository aiResponseRepository;

  /** Service for AI interactions. */
  private final AIService aiService;

  /** Template for GridFS operations. */
  private final GridFsTemplate gridFsTemplate;

  /** Repository for managing attempt data persistence operations. */
  private final AttemptRepository attemptRepository;

  /** Repository for managing exercise data persistence operations. */
  private final ExerciseRepository exerciseRepository;

  /**
   * Constructs a new AIResponseService with the specified dependencies.
   *
   * @param aiService the AI service for generating answers
   * @param aiResponseRepository the repository for AI responses
   * @param gridFsTemplate the GridFS template for file operations
   * @param attemptRepository the repository for attempts
   * @param exerciseRepository the repository for exercises
   */
  @Autowired
  public AIResponseService(
      AIService aiService,
      AIResponseRepository aiResponseRepository,
      GridFsTemplate gridFsTemplate,
      AttemptRepository attemptRepository,
      ExerciseRepository exerciseRepository) {
    this.aiService = aiService;
    this.aiResponseRepository = aiResponseRepository;
    this.gridFsTemplate = gridFsTemplate;
    this.attemptRepository = attemptRepository;
    this.exerciseRepository = exerciseRepository;
  }

  /**
   * Creates a new AIResponse from the specified question. Persists the response in the database.
   *
   * @param question the question to be asked
   * @return the AIResponse containing the answer
   */
  public AIResponse createAIResponse(String question) {
    final String answer = aiService.questionAnswer(question);
    return aiResponseRepository.save(new AIResponse(answer));
  }

  private static boolean isValidAnswerIndex(Attempt attempt, int questionIndex) {
    final List<CheckedAnswer> checkedAnswers = attempt.getCheckedAnswers();
    final List<Answer> answers = attempt.getAnswers();
    return questionIndex < checkedAnswers.size()
        && questionIndex < answers.size()
        && !checkedAnswers.get(questionIndex).isCorrect();
  }

  private static String buildMultipleChoicePrompt(
      MultipleChoiceQuestion question, Set<Integer> selectedOptions) {
    final StringBuilder bld = new StringBuilder(512);
    bld.append(
        """
        This is a multiple choice question where one selects which options they think are correct
        from a list of options. To answer correctly, one needs to select all correct options and
        no incorrect options out of that list of options. If I miss a correct option, tell me I
        should have selected it and why. If I select an incorrect option, tell me I should have
        not selected it and why. The question has these options:
        """);

    final List<String> options = question.getOptions();
    final Set<Integer> correctOptions = question.getCorrectAnswerValue();

    for (int i = 0; i < options.size(); i++) {
      bld.append(options.get(i));
      if (correctOptions.contains(i)) {
        bld.append(" (correct)");
      } else {
        bld.append(" (incorrect)");
      }
      bld.append('\n');
    }

    bld.append("\nI have selected these options:\n");
    if (selectedOptions == null || selectedOptions.isEmpty()) {
      bld.append("not answered\n");
    } else {
      for (final int selectedOption : selectedOptions) {
        bld.append(options.get(selectedOption)).append('\n');
      }
    }

    return bld.toString();
  }

  private static String buildTrueFalsePrompt(TrueFalseQuestion question, TrueFalseAnswer answer) {
    final String answerValue;
    if (answer == null) {
      answerValue = "not answered";
    } else {
      answerValue = String.valueOf(answer.value());
    }
    return String.format(
        "%nThis is a true/false question. The correct answer is: %b%nMy answer is: %s",
        question.getCorrectAnswerValue(), answerValue);
  }

  private static String buildShortAnswerPrompt(ShortQuestion question, ShortAnswer answer) {
    final String answerText;
    if (answer == null) {
      answerText = "not answered";
    } else {
      answerText = answer.originalText();
    }
    return String.format(
        "%nThis is a short answer question. For an answer to be correct, "
            + "it should contain these keywords: %s%n"
            + "My answer was: %s%n"
            + "Please understand my answer as a whole sentence.: ",
        String.join(", ", question.getCorrectAnswerValue()), answerText);
  }

  private static String buildQuestionPrompt(AbstractQuestion question, Answer answer) {
    if (question instanceof MultipleChoiceQuestion q && answer instanceof MultipleChoiceAnswer a) {
      return buildMultipleChoicePrompt(q, a.value());
    } else if (question instanceof TrueFalseQuestion q && answer instanceof TrueFalseAnswer a) {
      return buildTrueFalsePrompt(q, a);
    } else if (question instanceof ShortQuestion q && answer instanceof ShortAnswer a) {
      return buildShortAnswerPrompt(q, a);
    } else {
      throw new IllegalArgumentException("Invalid question or answer type");
    }
  }

  /**
   * Generates AI feedback for a specific question
   *
   * @param attemptId attempt ID
   * @param questionIndex answer index in the attempt
   * @return Optional containing an AIAttemptResponse if successful, or an empty Optional if the
   *     attempt is not found or the answer index is invalid (out of bounds or for a correct answer)
   */
  public Optional<AIAttemptResponse> generateResponseForIncorrectAnswer(
      String attemptId, int questionIndex) {
    final Optional<Attempt> attemptOpt = attemptRepository.findById(attemptId);
    final Optional<Exercise> exerciseOpt =
        attemptOpt.flatMap(attempt -> exerciseRepository.findById(attempt.getExerciseid()));

    if (attemptOpt.isEmpty() || exerciseOpt.isEmpty()) {
      return Optional.empty();
    }

    final Attempt attempt = attemptOpt.get();

    if (!isValidAnswerIndex(attempt, questionIndex)) {
      return Optional.empty();
    }

    final Answer answer = attempt.getAnswers().get(questionIndex);
    final Exercise exercise = exerciseOpt.get();
    final VariableQuestion varQuestion = exercise.getQuestions().get(questionIndex);
    final AbstractQuestion question =
        varQuestion.getVariant(attempt.getVariantsAnswered().get(questionIndex));

    final String prompt =
        "Please give me feedback why my answer is incorrect. The questions asks:\n"
            + question.getText()
            + buildQuestionPrompt(question, answer);

    final String aiResponseText = aiService.questionAnswer(prompt);

    AIAttemptResponse aiResponse = new AIAttemptResponse(aiResponseText, attemptId, questionIndex);
    aiResponse = aiResponseRepository.save(aiResponse);

    attempt.addAIResponse(aiResponse);
    attemptRepository.save(attempt);

    return Optional.of(aiResponse);
  }

  /**
   * Creates a new AIResponse from the specified question and file context. Persists the response in
   * the database.
   *
   * @param fileAIPromptDTO the DTO containing the file ID, text selected by the user, and the
   *     question they have about it
   * @return an Optional containing the AIMaterialResponse if the file is found and the answer is
   *     generated, or an empty Optional if the file is not found or an error occurs when reading it
   */
  public Optional<AIFileResponse> questionAnswerWithFileContext(FileAIPromptDTO fileAIPromptDTO) {
    final GridFSFile file =
        gridFsTemplate.findOne(new Query(Criteria.where("_id").is(fileAIPromptDTO.fileId())));
    if (file == null) {
      return Optional.empty();
    }
    final GridFsResource resource = gridFsTemplate.getResource(file);
    final String context;
    try (InputStream inputStream = resource.getContent()) {
      context = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      LOGGER.error("Failed to read file content: {}", e.getMessage(), e);
      return Optional.empty();
    }
    LOGGER.info("Finished loading the file");
    final String answer =
        aiService.questionAnswer(
            "I selected this part of the text: "
                + fileAIPromptDTO.selectedText()
                + "\nAnd want you to answer this question: "
                + fileAIPromptDTO.prompt()
                + "\nBase your answer mostly on the following text: "
                + context);
    return Optional.of(
        aiResponseRepository.save(
            new AIFileResponse(
                answer,
                fileAIPromptDTO.fileId(),
                fileAIPromptDTO.prompt(),
                fileAIPromptDTO.selectedText(),
                fileAIPromptDTO.ownerUserId())));
  }

  /**
   * Retrieves all AIFileResponse objects associated with a specific file ID.
   *
   * @param fileId the ID of the file associated with the AI responses
   * @return a list of AIFileResponse objects matching the given file ID
   */
  public List<AIFileResponse> getAllResponsesFromAFile(String fileId) {
    return aiResponseRepository.findByFileId(fileId);
  }

  /**
   * Retrieves all public AIFileResponse objects associated with a specific file ID.
   *
   * @param fileId the ID of the file associated with the AI responses
   * @return a list of public AIFileResponse objects matching the given file ID
   */
  public List<AIFileResponse> getAllPublicResponsesFromAFile(String fileId) {
    return aiResponseRepository.findByFileIdAndPublished(fileId);
  }

  /**
   * Retrieves all AIFileResponse objects associated with a specific file ID and owner user ID.
   *
   * @param fileId the ID of the file associated with the AI responses
   * @param ownerUserId the ID of the user associated with the AI responses
   * @return a list of AIFileResponse objects matching the given file ID and owner user ID.
   */
  public List<AIFileResponse> getAllResponsesFromAFileForUser(String fileId, String ownerUserId) {
    return aiResponseRepository.findByFileIdAndOwnerUserId(fileId, ownerUserId);
  }

  /**
   * Retrieves all published AI‐generated feedback for every attempt of the given exercise.
   *
   * @param exerciseId the ID of the exercise associated with the AI responses
   * @return a list of AIAttemptResponse objects matching the given exercise ID
   */
  public List<AIAttemptResponse> getAllPublishedResponsesFromAttemptsOfExercise(String exerciseId) {
    final List<String> attemptIds =
        attemptRepository.findByExerciseidContaining(exerciseId).stream()
            .map(Attempt::getAttemptid)
            .toList();

    if (attemptIds.isEmpty()) {
      return List.of();
    }

    return aiResponseRepository.findByAttemptIdAndPublished(attemptIds);
  }

  /**
   * Retrieves all AI‐generated feedback for every attempt of the given exercise.
   *
   * @param exerciseId the ID of the exercise associated with the AI responses
   * @return a list of AIAttemptResponse objects matching the given exercise ID
   */
  public List<AIAttemptResponse> getAllResponsesFromAttemptsOfExercise(String exerciseId) {
    final List<String> attemptIds =
        attemptRepository.findByExerciseidContaining(exerciseId).stream()
            .map(Attempt::getAttemptid)
            .toList();

    if (attemptIds.isEmpty()) {
      return List.of();
    }

    return aiResponseRepository.findByAttemptId(attemptIds);
  }

  /**
   * Toggles the published flag on any AIResponse (file or attempt).
   *
   * @param aiId the ID of the AIResponse to be updated
   * @return save the updated AIResponse with the proper published flag
   */
  public AIResponse setPublished(String aiId, boolean published) {
    final AIResponse r =
        aiResponseRepository
            .findById(aiId)
            .orElseThrow(() -> new IllegalArgumentException(AI_RESPONSE_NOT_FOUND + aiId));
    r.setPublished(published);
    return aiResponseRepository.save(r);
  }

  /**
   * Increments the thumbs up count for a specific AIResponse.
   *
   * @param aiId the ID of the AIResponse to be updated
   * @param userId the user's unique indentifier
   * @return the updated AIResponse
   */
  public Optional<AIResponse> likeResponse(String aiId, String userId) {
    final Optional<AIResponse> rOpt = aiResponseRepository.findById(aiId);
    if (rOpt.isPresent()) {
      final AIResponse r = rOpt.get();
      r.like(userId);
      return Optional.of(aiResponseRepository.save(r));
    } else {
      return Optional.empty();
    }
  }

  /**
   * Adds a dislike by the user to the AIResponse if the response is found.
   *
   * @param aiId the ID of the AIResponse to be updated
   * @param userId the user's Identifier ID
   * @return the updated AIResponse
   */
  public Optional<AIResponse> dislikeResponse(String aiId, String userId) {
    final Optional<AIResponse> rOpt = aiResponseRepository.findById(aiId);
    if (rOpt.isPresent()) {
      final AIResponse r = rOpt.get();
      r.dislike(userId);
      return Optional.of(aiResponseRepository.save(r));
    } else {
      return Optional.empty();
    }
  }

  /**
   * Adds a comment to an AI response.
   *
   * @param aiID the ID of the AI response to update
   * @param comment the comment text
   * @return the updated list of comments for the AI response
   * @throws IllegalArgumentException if the AI response is not found
   */
  public AIResponse addComment(String aiID, String comment) {
    final AIResponse r =
        aiResponseRepository
            .findById(aiID)
            .orElseThrow(() -> new IllegalArgumentException(AI_RESPONSE_NOT_FOUND + aiID));
    r.addComment(comment);
    return aiResponseRepository.save(r);
  }

  /**
   * Updates the comment for an AI response.
   *
   * @param aiId the ID of the AI response to update
   * @param comment the new comment text
   * @return the updated AI response
   * @throws IllegalArgumentException if the AI response is not found
   */
  public AIResponse updateComment(String aiId, String comment, int index) {
    final AIResponse r =
        aiResponseRepository
            .findById(aiId)
            .orElseThrow(() -> new IllegalArgumentException(AI_RESPONSE_NOT_FOUND + aiId));
    final List<String> comments = r.getComments();
    comments.set(index, comment);
    r.setComments(comments);
    return aiResponseRepository.save(r);
  }

  /**
   * Retrieves all AI responses that are similar to the specified short answer in the given attempt.
   *
   * @param attemptId the ID of the attempt
   * @param answerIndex the index of the answer in the attempt
   * @return an Optional containing a list of similar AI responses if found, or an empty Optional
   *     otherwise
   */
  public Optional<List<AIAttemptResponse>> shortAnswerSimilarityAndResponses(
      String attemptId, int answerIndex) {
    final Optional<Attempt> attemptOpt = attemptRepository.findById(attemptId);
    final Optional<Exercise> exerciseOpt =
        attemptOpt.flatMap(attempt -> exerciseRepository.findById(attempt.getExerciseid()));

    if (exerciseOpt.isEmpty() || attemptOpt.isEmpty()) {
      return Optional.empty();
    }

    final Attempt currentAttempt = attemptOpt.get();

    final Answer currentAnswer = currentAttempt.getAnswers().get(answerIndex);
    final CheckedAnswer currentCheckedAnswer = currentAttempt.getCheckedAnswers().get(answerIndex);

    if (!(currentAnswer instanceof ShortAnswer currentShortAnswer)
        || currentCheckedAnswer.isCorrect()) {
      throw new IllegalArgumentException(
          "Answer at index " + answerIndex + " is not a short answer or is correct");
    }

    final List<Attempt> attempts =
        attemptRepository.findByExerciseidContaining(currentAttempt.getExerciseid()).stream()
            .filter(
                a ->
                    a.getVariantsAnswered()
                        .get(answerIndex)
                        .equals(currentAttempt.getVariantsAnswered().get(answerIndex)))
            .toList();
    final List<AIAttemptResponse> similarResponses = new ArrayList<>();
    for (final Attempt otherAttempt : attempts) {
      final Answer otherAnswer = otherAttempt.getAnswers().get(answerIndex);
      final CheckedAnswer otherCheckedAnswer = otherAttempt.getCheckedAnswers().get(answerIndex);

      if (!otherCheckedAnswer.isCorrect() && otherAnswer instanceof ShortAnswer otherShortAnswer) {
        final String prompt =
            """
                    Compare the following incorrect answers for similarity:%n
                    1. Answer 1: "%s"%n
                    2. Answer 2: "%s"%n
                    Respond with 'true' if they are similar, otherwise 'false'.
                    """
                .formatted(currentShortAnswer.value(), otherShortAnswer.value());

        final String aiResponse = aiService.questionAnswer(prompt);

        if ("true".equalsIgnoreCase(aiResponse.strip())) {
          similarResponses.addAll(
              otherAttempt.getAiResponses().stream()
                  .filter(AIAttemptResponse::isPublished)
                  .toList());
        }
      }
    }
    if (similarResponses.isEmpty()) {
      return Optional.empty();
    } else {
      return Optional.of(similarResponses);
    }
  }

  /**
   * Retrieves all published AI responses that have been made with the same context as the specified
   * answer in the specified attempt. Ignores responses from the specified attempt itself.
   *
   * @param attemptId the ID of the attempt
   * @param answerIndex the index of the answer in the attempt
   * @return an Optional with the list of published AI responses if the attempt id and answer index
   *     are valid, an empty Optional otherwise
   */
  public Optional<List<AIAttemptResponse>> getPublishedResponsesForAnswer(
      String attemptId, int answerIndex) {

    final Optional<Attempt> attemptOpt = attemptRepository.findById(attemptId);

    if (attemptOpt.isEmpty()) {
      return Optional.empty();
    }
    final Attempt attempt = attemptOpt.get();
    if (answerIndex < 0 || attempt.getAnswers().size() <= answerIndex) {
      return Optional.empty();
    }

    List<Attempt> attempts = attemptRepository.findByExerciseidContaining(attempt.getExerciseid());
    // remove the attempts of the same id from the list
    attempts.removeIf(a -> a.getAttemptid().equals(attemptId));
    // Filter attempts to get those that are to the same exercise
    attempts =
        attempts.stream().filter(a -> a.getExerciseid().equals(attempt.getExerciseid())).toList();
    // Filter again to get those that have the same exact answer
    attempts =
        attempts.stream()
            .filter(
                a ->
                    (a.getAnswers().get(answerIndex).value() != null
                            && a.getAnswers()
                                .get(answerIndex)
                                .value()
                                .equals(attempt.getAnswers().get(answerIndex).value()))
                        || (a.getAnswers().get(answerIndex).value() == null
                            && attempt.getAnswers().get(answerIndex).value() == null))
            .toList();
    // Filter again to get those that are answering the same variant
    attempts =
        attempts.stream()
            .filter(
                a ->
                    a.getVariantsAnswered()
                        .get(answerIndex)
                        .equals(attempt.getVariantsAnswered().get(answerIndex)))
            .toList();
    // get all the published AI responses from these attempts to the answer at answerIndex
    final List<AIAttemptResponse> aiResponses =
        attempts.stream()
            .flatMap(a -> a.getAiResponses().stream())
            .filter(AIResponse::isPublished)
            .filter(r -> r.getIndex() == answerIndex)
            .toList();

    return Optional.of(aiResponses);
  }
}
