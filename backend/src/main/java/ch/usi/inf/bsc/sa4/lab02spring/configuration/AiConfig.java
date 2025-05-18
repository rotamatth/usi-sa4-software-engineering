package ch.usi.inf.bsc.sa4.lab02spring.configuration;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

  @Bean
  public PromptTemplate variantPromptTemplate() {
    String template =
        """
        You are an expert question‐writer. Given a question and its existing variants,
        generate ONE new variant of the SAME type and TOPIC. Return output strictly as JSON:
        {
          "text": "...",
          // "options": […],           // for MCQ questions
          // "correctAnswer": …        // boolean or index set
        }
        Question: {{questionText}}
        Existing variants: {{existingVariants}}
        """;

    return new PromptTemplate(template);
  }
}
