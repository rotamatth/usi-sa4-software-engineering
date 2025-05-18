package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.FileAIPromptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIResponse;
import ch.usi.inf.bsc.sa4.lab02spring.service.AIResponseService;
import java.util.List;
import java.util.Optional;

import ch.usi.inf.bsc.sa4.lab02spring.service.AIService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = AIResponseController.class)
@AutoConfigureMockMvc(addFilters = false) // disables security filters like CSRF etc.
class AIResponseControllerTest {
  @Autowired MockMvc mockMvc;

  @MockBean private AIResponseService aiResponseService;
  @MockBean private AIService aiService;

  @Test
  @DisplayName("POST /ai/materialPrompt returns AIResponseDTO")
  void postMaterialQuestionForAI_returnsResponse() throws Exception {
    FileAIPromptDTO promptDTO = new FileAIPromptDTO("user123", "file123", "selected", "What?");
    Optional<AIFileResponse> mockOptional =
            Optional.of(new AIFileResponse("answer", "file123", "What?", "selected", "owner123"));

    when(aiResponseService.questionAnswerWithFileContext(any(FileAIPromptDTO.class)))
            .thenReturn(mockOptional);

    mockMvc
            .perform(post("/ai/materialPrompt").flashAttr("fileAIPromptDTO", promptDTO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.response").value("answer"));
  }

  @Test
  @DisplayName("GET /ai/getAllResponses/{fileId} returns all responses")
  void getAllResponses_returnsList() throws Exception {
    List<AIFileResponse> responses =
            List.of(
                    new AIFileResponse("r1", "file123", "prompt", "selected", "user123"),
                    new AIFileResponse("r2", "file123", "prompt", "selected", "user123"));

    when(aiResponseService.getAllResponsesFromAFile("file123")).thenReturn(responses);

    mockMvc
            .perform(get("/ai/getAllResponses/file123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
  }

  @Test
  @DisplayName("GET /ai/getPublicResponses/{fileId} returns public responses")
  void getAllPublicResponses_returnsList() throws Exception {
    List<AIFileResponse> responses =
            List.of(
                    new AIFileResponse("r1", "file123", "prompt", "selected", "user123"),
                    new AIFileResponse("r2", "file123", "prompt", "selected", "user123"));

    when(aiResponseService.getAllPublicResponsesFromAFile("file123")).thenReturn(responses);

    mockMvc
            .perform(get("/ai/getPublicResponses/file123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
  }

  @Test
  @DisplayName("POST /ai/{aiID}/thumbsUp returns updated response")
  void thumbsUp_returnsUpdatedResponse() throws Exception {
    Optional<AIResponse> updated = Optional.of(new AIResponse("upvoted"));

    when(aiResponseService.likeResponse("r1", "u1")).thenReturn(updated);

    mockMvc
            .perform(post("/ai/r1/thumbsUp").param("userId", "u1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.response").value("upvoted"));
  }

  @Test
  @DisplayName("POST /ai/{aiID}/thumbsDown returns updated response")
  void thumbsDown_returnsUpdatedResponse() throws Exception {
    Optional<AIResponse> updated = Optional.of(new AIResponse("downvoted"));

    when(aiResponseService.dislikeResponse("r2", "u2")).thenReturn(updated);

    mockMvc
            .perform(post("/ai/r2/thumbsDown").param("userId", "u2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.response").value("downvoted"));
  }

  @Test
  @DisplayName("POST /ai/generateResponse/{attemptId}/{answerIndex} returns generated response")
  void generateFeedbackForQuestion_returnsAIAttemptResponse() throws Exception {
    Optional<AIAttemptResponse> generated =
            Optional.of(new AIAttemptResponse("generated", "a10", 1));

    when(aiResponseService.generateResponseForIncorrectAnswer("a10", 1)).thenReturn(generated);

    mockMvc
            .perform(post("/ai/generateResponse/a10/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.response").value("generated"));
  }

  @Test
  @DisplayName("GET /ai/{eid}/getAllAnswers returns published attempt responses")
  void getAllAnswers_returnsPublishedResponsesForExercise() throws Exception {
    List<AIAttemptResponse> stubbed =
            List.of(
                    new AIAttemptResponse("resp1", "att1", 0), new AIAttemptResponse("resp2", "att2", 1));
    when(aiResponseService.getAllResponsesFromAttemptsOfExercise("e1")).thenReturn(stubbed);

    mockMvc
            .perform(get("/ai/e1/getAllAnswers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].response").value("resp1"))
            .andExpect(jsonPath("$[1].response").value("resp2"));
  }

  @Test
  @DisplayName("POST /ai/{aiID}/publish toggles published flag")
  void publish_togglesPublishedFlagAndReturnsUpdated() throws Exception {
    AIAttemptResponse updated = new AIAttemptResponse("updatedAnswer", "attX", 0);
    when(aiResponseService.setPublished("r1", false)).thenReturn(updated);

    mockMvc
            .perform(post("/ai/r1/publish").param("published", "false"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.response").value("updatedAnswer"));
  }
}