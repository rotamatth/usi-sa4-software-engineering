package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.FileAIPromptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import ch.usi.inf.bsc.sa4.lab02spring.repository.AIResponseRepository;
import com.mongodb.client.gridfs.model.GridFSFile;
import java.io.IOException;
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

  /**
   * Constructor for AIResponseService. Used by Spring Boot to inject dependencies.
   *
   * @param aiService the AI service
   * @param aiResponseRepository the AI response repository
   * @param gridFsTemplate the GridFS template
   */
  @Autowired
  public AIResponseService(
      AIService aiService,
      AIResponseRepository aiResponseRepository,
      GridFsTemplate gridFsTemplate) {
    this.aiService = aiService;
    this.aiResponseRepository = aiResponseRepository;
    this.gridFsTemplate = gridFsTemplate;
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
    try {
      context = new String(resource.getContent().readAllBytes(), StandardCharsets.UTF_8);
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
   * @return the updated AIResponse
   */
  public AIResponse thumbsUp(String aiId) {
    AIResponse r =
        aiResponseRepository
            .findById(aiId)
            .orElseThrow(
                () -> new IllegalArgumentException("No AIResponse found with id: " + aiId));
    r.addLike();
    return aiResponseRepository.save(r);
  }

  /**
   * Decrements the thumbs down count for a specific AIResponse.
   *
   * @param aiId the ID of the AIResponse to be updated
   * @return the updated AIResponse **
   */
  public AIResponse thumbsDown(String aiId) {
    AIResponse r =
        aiResponseRepository
            .findById(aiId)
            .orElseThrow(
                () -> new IllegalArgumentException("No AIResponse found with id: " + aiId));
    r.addDislike();
    return aiResponseRepository.save(r);
  }
}
