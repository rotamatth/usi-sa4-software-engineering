package ch.usi.inf.bsc.sa4.lab02spring.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.FileAIPromptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIAttemptResponse;
import ch.usi.inf.bsc.sa4.lab02spring.model.ai_responses.AIFileResponse;
import ch.usi.inf.bsc.sa4.lab02spring.service.AIResponseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AIResponseController.class)
public class AIResponseControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockBean private AIResponseService aiResponseService;

  @Autowired private ObjectMapper objectMapper;

  private AIFileResponse mockFileResponse;
  private AIAttemptResponse mockAttemptResponse;
  private FileAIPromptDTO mockFileAIPromptDTO;

  @BeforeEach
  void setUp() {
    mockFileResponse =
        new AIFileResponse("Test Response", "file1", "Test Question", "Selected Text");
    mockFileResponse.setId("1");
    mockFileResponse.setPublished(true);

    mockAttemptResponse = new AIAttemptResponse("Test Response", "attempt1", 0);
    mockAttemptResponse.setId("2");
    mockAttemptResponse.setPublished(true);

    mockFileAIPromptDTO = new FileAIPromptDTO("file1", "Selected Text", "Test Question");
  }

  @Test
  void postMaterialQuestionForAI_ShouldReturnAIResponse() throws Exception {
    when(aiResponseService.questionAnswerWithFileContext(any()))
        .thenReturn(Optional.of(mockFileResponse));

    MockMultipartFile file =
        new MockMultipartFile(
            "file", "test.txt", MediaType.TEXT_PLAIN_VALUE, "Test Content".getBytes());

    mockMvc
        .perform(
            post("/ai/materialPrompt")
                .param("fileId", mockFileAIPromptDTO.fileId())
                .param("selectedText", mockFileAIPromptDTO.selectedText())
                .param("prompt", mockFileAIPromptDTO.prompt())
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .content(file.getBytes()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(mockFileResponse.getId()))
        .andExpect(jsonPath("$.response").value(mockFileResponse.getResponse()));
  }

  @Test
  void getAllResponses_ShouldReturnListOfResponses() throws Exception {
    List<AIFileResponse> responses = Arrays.asList(mockFileResponse);
    when(aiResponseService.getAllResponsesFromAFile("file1")).thenReturn(responses);

    mockMvc
        .perform(get("/ai/getAllResponses/file1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(mockFileResponse.getId()))
        .andExpect(jsonPath("$[0].response").value(mockFileResponse.getResponse()));
  }

  @Test
  void getAllPublicResponses_ShouldReturnListOfPublicResponses() throws Exception {
    List<AIFileResponse> responses = Arrays.asList(mockFileResponse);
    when(aiResponseService.getAllPublicResponsesFromAFile("file1")).thenReturn(responses);

    mockMvc
        .perform(get("/ai/getPublicResponses/file1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(mockFileResponse.getId()))
        .andExpect(jsonPath("$[0].response").value(mockFileResponse.getResponse()));
  }

  @Test
  void generateFeedbackForQuestion_ShouldReturnAIResponse() throws Exception {
    when(aiResponseService.generateResponseForIncorrectAnswer("attempt1", 0))
        .thenReturn(Optional.of(mockAttemptResponse));

    mockMvc
        .perform(post("/ai/generateResponse/attempt1/0"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(mockAttemptResponse.getId()))
        .andExpect(jsonPath("$.response").value(mockAttemptResponse.getResponse()));
  }

  @Test
  void generateFeedbackForQuestion_WhenNoResponse_ShouldReturnNotFound() throws Exception {
    when(aiResponseService.generateResponseForIncorrectAnswer("attempt1", 0))
        .thenReturn(Optional.empty());

    mockMvc.perform(post("/ai/generateResponse/attempt1/0")).andExpect(status().isNotFound());
  }
}
