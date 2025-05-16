package ch.usi.inf.bsc.sa4.lab02spring.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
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
  /**
   * Generates a new variant of a question based on the provided prompt and existing variants.
   *
   * @param questionText the text of the question to be used as a prompt
   * @param existingVariants a list of existing variants of the question
   * @param template the prompt template to be used for generating the variant
   * @return the generated variant as a string
   */
  public String generateVariantFromPrompt(
      String questionText, List<String> existingVariants, PromptTemplate template) {
    Map<String, Object> variables = new HashMap<>();
    variables.put("questionText", questionText);
    variables.put(
        "existingVariants",
        existingVariants.stream()
            .map(v -> "\"" + v.replace("\"", "\\\"") + "\"")
            .collect(Collectors.joining(",", "[", "]")));

    Message message = template.createMessage(variables);
    List<Message> messages = List.of(message);

    return chatClient.prompt().messages(messages).call().content();
  }
}
