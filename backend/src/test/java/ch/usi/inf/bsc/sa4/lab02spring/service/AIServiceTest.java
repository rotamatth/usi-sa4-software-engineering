package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;

class AIServiceTest {

  @Test
  @DisplayName("questionAnswer should return mocked AI response")
  void questionAnswer_returnsMockedResponse() {
    // Arrange
    ChatModel mockModel = mock(ChatModel.class);

    // This mocks chained methods like .prompt().user().call().content()
    ChatClient mockClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);

    try (MockedStatic<ChatClient> mockedStatic = mockStatic(ChatClient.class)) {
      mockedStatic.when(() -> ChatClient.create(mockModel)).thenReturn(mockClient);

      when(mockClient.prompt().user("What is AI?").call().content()).thenReturn("Mocked answer");

      AIService service = new AIService(mockModel);

      String result = service.questionAnswer("What is AI?");

      assertEquals("Mocked answer", result);
    }
  }
}
