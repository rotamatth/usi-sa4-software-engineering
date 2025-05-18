package ch.usi.inf.bsc.sa4.lab02spring.model;

public class AIPrompts {
  public static final String TRUE_FALSE_VARIANT_TEMPLATE =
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

  public static final String SHORT_ANSWER_VARIANT_TEMPLATE =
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

  public static final String MULTIPLE_CHOICE_VARIANT_TEMPLATE =
      """
            You are an expert multiple-choice question-writer. Given the common text (stem) of a question
            and its existing variants, generate ONE new variant (rephrase the question) on the same topic.
            Return output strictly as JSON:
            {
              "text": "...",
              "correctAnswer": "A|B|C|D",
              "distractors": ["A", "B", "C", "D"]
            }
            Common text: {{commonText}}
            Existing variants: {{existingVariants}}
            """;

  public AIPrompts() {}
}
