package ch.usi.inf.bsc.sa4.lab02spring.configuration;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class QuestionPromptConfig {

  /**
   * Variant template for True/False questions.
   * Expects:
   *   - commonText: the shared stem of the question
   *   - existingVariants: JSON array of existing variant objects
   * Returns JSON with:
   *   - text: the question text
   *   - correctAnswer: true/false
   */
  @Bean
  public PromptTemplate trueFalseVariantTemplate() {
    String template =
            """
            You are an expert True/False question‐writer. Given the common text (stem) of a statement
            and its existing variants, generate ONE new statement variant with the SAME meaning but
            reworded. Return output strictly as JSON:
            {
              "text": "...",
              "correctAnswer": true|false
            }
            Common text: {{commonText}}
            Existing variants: {{existingVariants}}
            """;
    return new PromptTemplate(template);
  }

  /**
   * Variant template for Short Answer questions.
   * Expects:
   *   - commonText: the shared stem of the question
   *   - existingVariants: JSON array of existing variant objects
   * Returns JSON with:
   *   - text: the question text
   *   - requiredKeywords: comma‐separated keywords or a phrase indicating what must appear
   *     in a correct answer.
   */
  @Bean
  public PromptTemplate shortAnswerVariantTemplate() {
    String template =
            """
            You are an expert short-answer question-writer. Given the common text (stem) of a question
            and its existing variants, generate ONE new variant (rephrase the question) on the same topic.
            Return output strictly as JSON:
            {
              "text": "...",
              "CorrectAnswerValue": "A concise one-sentence answer here."
            }
            Common text: {{commonText}}
            Existing variants: {{existingVariants}}
            """;
    return new PromptTemplate(template);
  }


  /**
   * Variant template for Multiple Choice questions.
   * Expects:
   *   - commonText: the shared stem of the question
   *   - existingVariants: JSON array of existing variant objects
   * Returns JSON with:
   *   - text: the question text
   *   - options: array of answer option strings
   *   - correctOptions: array of indices (0‐based) of the correct option(s)
   */
  @Bean
  public PromptTemplate multipleChoiceVariantTemplate() {
    String template =
            """
            You are an expert multiple‐choice question‐writer. Given the common text (stem) of a question
            and its existing variants, generate ONE new variant with four answer options (A–D) on the same
            topic. Return output strictly as JSON:
            {
              "text": "...",
              "options": ["Option A", "Option B", "Option C", "Option D"],
              "correctOptions": [index1, index2]
            }
            Common text: {{commonText}}
            Existing variants: {{existingVariants}}
            """;
    return new PromptTemplate(template);
  }
}