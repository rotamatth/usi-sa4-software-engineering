package ch.usi.inf.bsc.sa4.lab02spring.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Service class responsible for managing AI-related operations. This class provides methods to
 * interact with the AI chat model.
 */
@Service
public class AIService {
  /** The chat model used for AI interactions */
  private final ChatModel chatModel;

  /** The chat client used to send messages to the AI */
  private final ChatClient chatClient;

  /**
   * Constructs a new AIService with the specified chat model.
   *
   * @param chatModel the chat model to be used by the service
   */
  @Autowired
  public AIService(@Qualifier("ollamaChatModel") ChatModel chatModel) {
    this.chatModel = chatModel;
    this.chatClient = ChatClient.create(this.chatModel);
  }

  /**
   * Sends a question to the AI and retrieves the answer.
   *
   * @param question the question to be asked
   * @return the AI's response to the question
   */
  public String questionAnswer(String question) {
    return chatClient.prompt().user(question).call().content();
  }

  /* METHOD questionAnswer added so sonarQube doesn't complain of me not using chatClient
   * This is the method found in the example prof gave us */
}
