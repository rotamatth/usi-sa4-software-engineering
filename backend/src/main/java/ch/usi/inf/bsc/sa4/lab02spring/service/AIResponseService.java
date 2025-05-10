package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.FileAIPromptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Answer;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.model.Exercise;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AIResponseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AttemptRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.ExerciseRepository;
import ch.usi.inf.bsc.sa4.lab02spring.repository.UserRepository;
import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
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

  /** Logger for the AIResponseService class. */
  private static final Logger LOGGER = LoggerFactory.getLogger(AIResponseService.class);

  /** Repository for AI responses. */
  private final AIResponseRepository aiResponseRepository;

  /** Service for AI interactions. */
  private final AIService aiService;

  /** Template for GridFS operations. */
  private final GridFsTemplate gridFsTemplate;

  /** User repository for retrieving user information. */
  final UserRepository userRepository;

  /** Repository for managing attempt data persistence operations. */
  private final AttemptRepository attemptRepository;

  /** Repository for managing exercise data persistence operations. */
  private final ExerciseRepository exerciseRepository;

  /**
   * Constructor for AIResponseService. Used by Spring Boot to inject dependencies.
   *
   * @param aiService the AI service
   * @param aiResponseRepository the AI response repository
   * @param gridFsTemplate the GridFS template <<<<<<<
   *     src/main/java/ch/usi/inf/bsc/sa4/lab02spring/service/AIResponseService.java
   * @param userRepository the user repository for retrieving user information =======
   * @param attemptRepository the attempt repository
   * @param exerciseRepository the exercise repository >>>>>>>
   *     src/main/java/ch/usi/inf/bsc/sa4/lab02spring/service/AIResponseService.java
   */
  @Autowired
  public AIResponseService(
      AIService aiService,
      AIResponseRepository aiResponseRepository,
      GridFsTemplate gridFsTemplate,
      AttemptRepository attemptRepository,
      ExerciseRepository exerciseRepository,
      UserRepository userRepository) {
    this.aiService = aiService;
    this.aiResponseRepository = aiResponseRepository;
    this.gridFsTemplate = gridFsTemplate;
    this.attemptRepository = attemptRepository;
    this.exerciseRepository = exerciseRepository;
    this.userRepository = userRepository;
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
    final List<Boolean> checkedAnswers = attempt.getCheckedAnswers();
    final List<Answer> answers = attempt.getAnswers();

    if (questionIndex >= checkedAnswers.size()
        || questionIndex >= answers.size()
        || Boolean.TRUE.equals(checkedAnswers.get(questionIndex))) {
      return Optional.empty();
    }

    final Exercise exercise = exerciseOpt.get();
    final String question = exercise.getQuestions().get(questionIndex).getText();
    final String answer = answers.get(questionIndex).toString();
    final String correctAnswer =
        exercise.getQuestions().get(questionIndex).getCorrectAnswerValue().toString();

    final String prompt =
        String.format(
            "Question: %s%nStudent's answer: %s%nCorrect answer: %s%n"
                + "Please provide feedback on why this answer is incorrect and how to improve it.",
            question, answer, correctAnswer);

    final String aiResponseText = aiService.questionAnswer(prompt);

    // save the AI response into the database
    AIAttemptResponse aiResponse = new AIAttemptResponse(aiResponseText, attemptId, questionIndex);
    aiResponse = aiResponseRepository.save(aiResponse);

    // update the attempt with the new AI response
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
    final String answer =
        aiService.questionAnswer(
            "Take into consideration the content of this file: "
                + context
                + "\nThe user selected this part of the text: "
                + fileAIPromptDTO.selectedText()
                + "\nAnd wants you to answer this question: "
                + fileAIPromptDTO.prompt());
    return Optional.of(
        aiResponseRepository.save(
            new AIFileResponse(
                answer,
                fileAIPromptDTO.fileId(),
                fileAIPromptDTO.prompt(),
                fileAIPromptDTO.selectedText())));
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
   * Increments the thumbs up count for a specific AIResponse.
   *
   * @param aiId the ID of the AIResponse to be updated
   * @param username the user's name
   * @return the updated AIResponse
   */
  public AIResponse thumbsUp(String aiId, String username) {
    AIResponse r =
        aiResponseRepository
            .findById(aiId)
            .orElseThrow(
                () -> new IllegalArgumentException("AIResponse not found with id: " + aiId));
    r.addLike(username);
    return aiResponseRepository.save(r);
  }

  /**
   * Increments the thumbs down count for a specific AIResponse.
   *
   * @param aiId the ID of the AIResponse to be updated
   * @param username the user's name
   * @return the updated AIResponse
   */
  public AIResponse thumbsDown(String aiId, String username) {
    AIResponse r =
        aiResponseRepository
            .findById(aiId)
            .orElseThrow(
                () -> new IllegalArgumentException("AIResponse not found with id: " + aiId));
    r.addDislike(username);
    return aiResponseRepository.save(r);
  }

  /**
   * Adds a rating to an AI response. This method updates the like or dislike count based on the
   * rating value.
   *
   * @param aiResponseId the ID of the AIResponse to be rated
   * @param ratingValue the value of the rating (positive for like, negative for dislike)
   * @param username the username of the user giving the rating
   * @throws IllegalArgumentException if the AI response or user is not found
   */
  public void rateResponse(String aiResponseId, int ratingValue, String username) {
    AIResponse response =
        aiResponseRepository
            .findById(aiResponseId)
            .orElseThrow(
                () -> new IllegalArgumentException("No AIResponse found with id: " + aiResponseId));

    if (ratingValue > 0) {
      response.addLike(username);
    } else {
      response.addDislike(username);
    }
    aiResponseRepository.save(response);
  }
}
