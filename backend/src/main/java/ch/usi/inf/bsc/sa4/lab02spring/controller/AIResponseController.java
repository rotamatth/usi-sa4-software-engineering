package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AIResponseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CommentDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.FileAIPromptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.VariableQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import ch.usi.inf.bsc.sa4.lab02spring.service.AIResponseService;
import ch.usi.inf.bsc.sa4.lab02spring.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * This class is responsible for managing the endpoints related to AI responses. It is annotated
 * with @RestController to indicate that it is a REST.ful controller. The @RequestMapping annotation
 * specifies the base URL for all endpoints in this controller.
 */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/ai")
public class AIResponseController {

  /** Logger for logging messages and errors. */
  private static final Logger LOGGER = LoggerFactory.getLogger(AIResponseController.class);

  /** The AIResponseService instance for managing AI responses. */
  private final AIResponseService aiResponseService;

  /** The QuestionService instance for managing questions. */
  private final QuestionService questionService;

  /**
   * Constructor for AIResponseController. Used by Spring Boot to inject dependencies.
   *
   * @param aiResponseService the AI response service
   */
  @Autowired
  public AIResponseController(
      AIResponseService aiResponseService, QuestionService questionService) {
    this.aiResponseService = aiResponseService;
    this.questionService = questionService;
  }

  /**
   * Endpoint to post a question to the AI and get a response.
   *
   * @param fileAIPromptDTO the DTO containing the question and file information
   * @return the AI response
   */
  @PostMapping("/materialPrompt")
  public ResponseEntity<AIResponseDTO> postMaterialQuestionForAI(
      @ModelAttribute FileAIPromptDTO fileAIPromptDTO) {
    return ResponseEntity.of(
        aiResponseService.questionAnswerWithFileContext(fileAIPromptDTO).map(AIResponseDTO::new));
  }

  /**
   * Endpoint to get all responses by its file ID.
   *
   * @param fileId the ID of the file
   * @return the list of responses
   */
  @GetMapping("/getAllResponses/{fileId}")
  public List<AIResponseDTO> getAllResponses(@PathVariable String fileId) {
    return aiResponseService.getAllResponsesFromAFile(fileId).stream()
        .map(AIResponseDTO::new)
        .toList();
  }

  /**
   * Endpoint to get all responses by its file ID and user ID.
   *
   * @param fileId the ID of the file
   * @param userId the ID of the user
   * @return the list of responses based on a file for the specific user
   */
  @GetMapping("/getSpecificUserResponses/{fileId}/{userId}")
  public List<AIResponseDTO> getSpecificUserResponses(
      @PathVariable String fileId, @PathVariable String userId) {
    return aiResponseService.getAllResponsesFromAFileForUser(fileId, userId).stream()
        .map(AIResponseDTO::new)
        .toList();
  }

  /**
   * Endpoint to get all public responses for a specific file.
   *
   * @param fileId the ID of the file
   * @return a list of public AI responses
   */
  @GetMapping("/getPublicResponses/{fileId}")
  public List<AIResponseDTO> getAllPublicResponses(@PathVariable String fileId) {
    return aiResponseService.getAllPublicResponsesFromAFile(fileId).stream()
        .map(AIResponseDTO::new)
        .toList();
  }

  /**
   * Endpoint to update an AI response with a thumbs up.
   *
   * @param aiId the ID of the AI response
   * @return the updated AI response
   */
  @PostMapping("/{aiID}/thumbsUp")
  public ResponseEntity<AIResponseDTO> thumbsUp(@PathVariable("aiID") String aiId, String userId) {
    final Optional<AIResponse> updated = aiResponseService.likeResponse(aiId, userId);
    return ResponseEntity.of(updated.map(AIResponseDTO::new));
  }

  /**
   * Endpoint to update an AI response with a thumbs down.
   *
   * @param aiId the ID of the AI response
   * @return the updated AI response
   */
  @PostMapping("/{aiID}/thumbsDown")
  public ResponseEntity<AIResponseDTO> thumbsDown(
      @PathVariable("aiID") String aiId, String userId) {
    final Optional<AIResponse> updated = aiResponseService.dislikeResponse(aiId, userId);
    return ResponseEntity.of(updated.map(AIResponseDTO::new));
  }

  /**
   * Retrieves the AIAnswers for attempts given an exerciseID (eid).
   *
   * @param eid the exercise ID
   * @return a list of AIResponseDTO objects
   */
  @GetMapping("/{eid}/getAllAnswersPublished")
  public List<AIResponseDTO> getAllAnswers(@PathVariable("eid") String eid) {
    return aiResponseService.getAllPublishedResponsesFromAttemptsOfExercise(eid).stream()
        .map(AIResponseDTO::new)
        .toList();
  }

  /**
   * Retrieves the AIAnswers for attempts given an exerciseID (eid).
   *
   * @param eid the exercise ID
   * @return a list of AIResponseDTO objects
   */
  @GetMapping("/{eid}/getAllAnswers")
  public List<AIResponseDTO> getAllAnswersUnpublished(@PathVariable("eid") String eid) {
    return aiResponseService.getAllResponsesFromAttemptsOfExercise(eid).stream()
        .map(AIResponseDTO::new)
        .toList();
  }

  /**
   * Retrieves the AIAnswers for attempts given an attemptID (attemptID) if there are at least 2
   * wrong and the Response is published.
   *
   * @param attemptID the attempt ID
   * @return a list of AIResponseDTO objects
   */
  @GetMapping("/{attemptID}/getResponsesForSimilarOpenAnswers")
  public List<AIResponseDTO> getResponsesForSimilarOpenAnswers(
      @PathVariable("attemptID") String attemptID, @RequestParam("answerIndex") int answerIndex) {
    final Optional<List<AIAttemptResponse>> aiResponses =
        aiResponseService.shortAnswerSimilarityAndResponses(attemptID, answerIndex);
    return aiResponses
        .map(responses -> responses.stream().map(AIResponseDTO::new).toList())
        .orElse(List.of());
  }

  /**
   * Generates a variant of a question given its ID and the index of the variant.
   *
   * @param eid the exercise ID
   * @param index the index of the variant
   * @return an Optional containing the generated VariableQuestion, or empty if not found
   */
  @PostMapping("/{eid}/generateVariant")
  public Optional<VariableQuestion> generateVariant(
      @PathVariable("eid") String eid, @RequestParam("index") int index) throws Exception {
    return questionService.generateVariant(eid, index);
  }

  /**
   * Change the published s tatus of an AIResponse given its ID and the new status.
   *
   * @param aiID the ID of the AIResponse
   * @param published published status
   * @return the updated AIResponseDTO object
   */
  @PostMapping("/{aiID}/publish")
  public AIResponseDTO publish(
      @PathVariable("aiID") String aiID, @RequestParam("published") boolean published) {
    final AIResponse updated = aiResponseService.setPublished(aiID, published);
    return new AIResponseDTO(updated);
  }

  /**
   * Generates an AI response for a specific incorrect answer of an attempt.
   *
   * @param attemptId attempt ID
   * @param answerIndex the index of the answer in the attempt
   * @return AI response
   */
  @PostMapping("/generateResponse/{attemptId}/{answerIndex}")
  public ResponseEntity<AIResponseDTO> generateFeedbackForQuestion(
      @PathVariable String attemptId, @PathVariable int answerIndex) {
    return ResponseEntity.of(
        aiResponseService
            .generateResponseForIncorrectAnswer(attemptId, answerIndex)
            .map(AIResponseDTO::new));
  }

  /**
   * Retrieves all published AI responses that have been made with the same context as the specified
   * answer in the specified attempt. Ignores responses from the specified attempt itself.
   *
   * @param attemptId the ID of the attempt
   * @param answerIndex the index of the answer in the attempt
   * @return a 200 with the list of AIResponseDTO objects if the attempt and answer are found, 404
   *     otherwise
   */
  @GetMapping("/publishedResponses/{attemptId}/{answerIndex}")
  @Operation(
      summary = "Get all published AI responses for a specific answer",
      description =
          "Retrieves all published AI responses that have been made with the same context as the specified answer in "
              + "the specified attempt. Ignores responses from the specified attempt itself.")
  public ResponseEntity<List<AIResponseDTO>> getPublishedResponsesForAnswer(
      @PathVariable String attemptId, @PathVariable int answerIndex) {
    final Optional<List<AIAttemptResponse>> aiResponsesOpt =
        aiResponseService.getPublishedResponsesForAnswer(attemptId, answerIndex);
    if (aiResponsesOpt.isPresent()) {
      final List<AIResponseDTO> aiResponseDTOs =
          aiResponsesOpt.get().stream().map(AIResponseDTO::new).toList();
      return ResponseEntity.ok(aiResponseDTOs);
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  /**
   * Adds a comment to an AI response.
   *
   * @param aiId the ID of the AI response
   * @param commentDTO the comment text
   * @return the updated AI response
   */
  @PostMapping("/{aiID}/addComment")
  public ResponseEntity<AIResponseDTO> addComment(
      @PathVariable("aiID") String aiId, @RequestBody CommentDTO commentDTO) {
    try {
      final AIResponse updated = aiResponseService.addComment(aiId, commentDTO.getComment());
      return ResponseEntity.ok(new AIResponseDTO(updated));
    } catch (IllegalArgumentException e) {
      LOGGER.error("Error adding AI comment", e);
      return ResponseEntity.badRequest().build();
    }
  }

  /**
   * Updates the comment for an AI response.
   *
   * @param aiId the ID of the AI response
   * @param commentDTO the new comment text
   * @return the updated AI response
   */
  @PostMapping("/{aiID}/updateComment")
  public ResponseEntity<AIResponseDTO> updateComment(
      @PathVariable("aiID") String aiId,
      @RequestBody CommentDTO commentDTO,
      @RequestParam int index) {
    try {
      final AIResponse updated =
          aiResponseService.updateComment(aiId, commentDTO.getComment(), index);
      return ResponseEntity.ok(new AIResponseDTO(updated));
    } catch (IllegalArgumentException e) {
      LOGGER.error("Error updating AI comment", e);
      return ResponseEntity.badRequest().build();
    }
  }
}
