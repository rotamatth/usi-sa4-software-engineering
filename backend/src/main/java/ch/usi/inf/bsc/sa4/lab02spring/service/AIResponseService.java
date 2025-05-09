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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;

@Service
public class AIResponseService {

  private final AIResponseRepository aiResponseRepository;

  private final AIService aiService;

  private final GridFsTemplate gridFsTemplate;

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
    String answer = aiService.questionAnswer(question);
    return aiResponseRepository.save(new AIResponse(answer));
  }

  /**
   * Creates a new AIResponse from the specified question and file context. Persists the response in
   * database.
   *
   * @param fileAIPromptDTO the DTO containing the file ID, text selected by the user, and the
   *     question they have about it
   * @return an Optional containing the AIMaterialResponse if the file is found and the answer is
   *     generated, or an empty Optional if the file is not found or an error occurs when reading it
   */
  public Optional<AIFileResponse> questionAnswerWithFileContext(FileAIPromptDTO fileAIPromptDTO) {
    GridFSFile file =
        gridFsTemplate.findOne(new Query(Criteria.where("_id").is(fileAIPromptDTO.fileId())));
    if (file == null) {
      return Optional.empty();
    }
    GridFsResource resource = gridFsTemplate.getResource(file);
    String context;
    try {
      context = new String(resource.getContent().readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      return Optional.empty();
    }
    String answer =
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

  public List<AIFileResponse> getAllResponsesFromAFile(String fileId) {
    return aiResponseRepository.findByFileId(fileId);
  }

  public List<AIFileResponse> getAllPublicResponsesFromAFile(String fileId) {
    return aiResponseRepository.findByFileIdAndPublished(fileId);
  }
}
