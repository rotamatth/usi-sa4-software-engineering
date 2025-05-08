package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AIResponseDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.FileAIPromptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.service.AIResponseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * This class is responsible for managing the endpoints related to AI responses. It is annotated
 * with @RestController to indicate that it is a RESTful controller. The @RequestMapping annotation
 * specifies the base URL for all endpoints in this controller.
 */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/ai")
public class AIResponseController {

  private final AIResponseService aiResponseService;

  @Autowired
  public AIResponseController(AIResponseService aiResponseService) {
    this.aiResponseService = aiResponseService;
  }

  @PostMapping("/materialPrompt")
  public ResponseEntity<AIResponseDTO> postMaterialQuestionForAI(
      @ModelAttribute FileAIPromptDTO fileAIPromptDTO) {
    return ResponseEntity.of(
        aiResponseService.questionAnswerWithFileContext(fileAIPromptDTO).map(AIResponseDTO::new));
  }
}
