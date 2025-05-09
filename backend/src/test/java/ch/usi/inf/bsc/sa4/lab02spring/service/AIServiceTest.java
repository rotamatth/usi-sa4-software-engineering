package ch.usi.inf.bsc.sa4.lab02spring.service;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ai.chat.model.ChatModel;

class AIServiceTest {

  @Mock private ChatModel chatModel;

  private AIService aiService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    aiService = new AIService(chatModel);
  }
}
