package ch.usi.inf.bsc.sa4.lab02spring.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ai.chat.client.ChatClient;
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
