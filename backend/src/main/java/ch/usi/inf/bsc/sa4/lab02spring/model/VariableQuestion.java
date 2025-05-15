package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.util.Pair;

/**
 * Represents a question with a number of possible variants. All the variants are of the same type.
 */
public class VariableQuestion {

  /** All the possible variants of the question. These questions are all the same type. */
  final List<AbstractQuestion> variants;

  /** The type of the question. All the variants are of this type. */
  final QuestionType type;

  /**
   * Creates a new variable question with the given initial question.
   *
   * @param initialQuestion the initial question to be added to the variants
   */
  public VariableQuestion(AbstractQuestion initialQuestion) {
    this.variants = new ArrayList<>();
    this.variants.add(initialQuestion);
    this.type = initialQuestion.getQuestionType();
  }

  /**
   * Creates a new variable question with the given variants and type. Should only be used to
   * reconstruct the object from the database.
   *
   * @param variants the list of variants
   * @param type the type of the question
   */
  @PersistenceCreator
  public VariableQuestion(List<AbstractQuestion> variants, QuestionType type) {
    this.variants = new ArrayList<>(variants);
    this.type = type;
  }

  /**
   * Get the nth variant of the question.
   *
   * @param variantIndex the index of the variant to get
   */
  public AbstractQuestion getVariant(int variantIndex) {
    return this.variants.get(variantIndex);
  }

  /**
   * Get a random variant of the question.
   *
   * @throws IllegalStateException if there are no variants available
   * @return the random variant of the question along with its index
   */
  public Pair<Integer, AbstractQuestion> getRandomVariant() {
    if (variants.isEmpty()) {
      throw new IllegalStateException("No variants available");
    }
    int randomIndex = ThreadLocalRandom.current().nextInt(variants.size());
    return Pair.of(randomIndex, variants.get(randomIndex));
  }

  /**
   * Adds a new variant to the question. The new variant must be of the same type as the existing
   * questions
   *
   * @param question the new variant to be added
   * @throws IllegalArgumentException if the question type of the new variant does not match the
   *     existing variants
   * @return the index of the new variant
   */
  public Integer addVariant(AbstractQuestion question) {
    if (question.getQuestionType() != this.type) {
      throw new IllegalArgumentException(
          "The question type of the new variant does not match the existing variants");
    }
    this.variants.add(question);
    return this.variants.size() - 1;
  }
}
