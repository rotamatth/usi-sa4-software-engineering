package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.util.Pair;

/**
 * Represents a question with a number of possible variants. All the variants are of the same type.
 */
public class VariableQuestion {

  /** SecureRandom instance for generating random numbers */
  private static final SecureRandom secureRandom = new SecureRandom();

  /**
   * All the possible variants of the question. These questions are all the same type. The first
   * variant is the original question.
   */
  private final List<AbstractQuestion> variants;

  /** The type of the question. All the variants are of this type. */
  private final QuestionType type;

  /**
   * Mistake counters for each variant. The index corresponds to the variant index.
   */
  private final List<Integer> mistakeCounters;

  /**
   * Creates a new variable question with the given initial question.
   *
   * @param initialQuestion the initial question to be added to the variants
   * @throws IllegalArgumentException if initialQuestion is null
   */
  public VariableQuestion(AbstractQuestion initialQuestion) {
    if (initialQuestion == null) {
      throw new IllegalArgumentException("Initial question cannot be null");
    }
    this.variants = new ArrayList<>();
    this.variants.add(initialQuestion);
    this.type = initialQuestion.getQuestionType();
    this.mistakeCounters = new ArrayList<>();
    this.mistakeCounters.add(0);
  }

  /**
   * Creates a new variable question with the given variants and type. Should only be used to
   * reconstruct the object from the database.
   *
   * @param variants the list of variants
   * @param type the type of the question
   * @throws IllegalArgumentException if variants is null or empty, or if type is null
   */
  @PersistenceCreator
  public VariableQuestion(List<AbstractQuestion> variants, QuestionType type) {
    if (variants == null || variants.isEmpty()) {
      throw new IllegalArgumentException("Variants list cannot be null or empty");
    }
    if (type == null) {
      throw new IllegalArgumentException("Question type cannot be null");
    }
    this.variants = new ArrayList<>(variants);
    this.type = type;
    this.mistakeCounters = new ArrayList<>(Collections.nCopies(variants.size(), 0));
  }

  /**
   * Get the type of the question.
   *
   * @return the type of the question
   */
  public QuestionType getQuestionType() {
    return type;
  }

  /**
   * Get the nth variant of the question.
   *
   * @param variantIndex the index of the variant to get
   * @throws IndexOutOfBoundsException if the index is out of range
   * @return the variant at the specified index
   */
  public AbstractQuestion getVariant(int variantIndex) {
    if (variantIndex < 0 || variantIndex >= variants.size()) {
      throw new IndexOutOfBoundsException("Variant index out of range: " + variantIndex);
    }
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
    final int randomIndex = secureRandom.nextInt(variants.size());
    return Pair.of(randomIndex, variants.get(randomIndex));
  }

  /**
   * Adds a new variant to the question. The new variant must be of the same type as the existing
   * questions.
   *
   * @param question the new variant to be added
   * @throws IllegalArgumentException if the question is null or if its type does not match the
   *     existing variants
   * @return the index of the new variant
   */
  public Integer addVariant(AbstractQuestion question) {
    if (question == null) {
      throw new IllegalArgumentException("Question cannot be null");
    }
    if (question.getQuestionType() != this.type) {
      throw new IllegalArgumentException(
          "The question type of the new variant does not match the existing variants");
    }
    this.variants.add(question);
    this.mistakeCounters.add(0);
    return this.variants.size() - 1;
  }

  /**
   * Get all variants of the question.
   *
   * @return an unmodifiable list of all variants
   */
  public List<AbstractQuestion> getAllVariants() {
    return Collections.unmodifiableList(new ArrayList<>(variants));
  }

  /**
   * Get the number of variants available.
   *
   * @return the number of variants
   */
  public int getVariantCount() {
    return variants.size();
  }

  /**
   * Remove a variant at the specified index.
   *
   * @param variantIndex the index of the variant to remove
   * @throws IndexOutOfBoundsException if the index is out of range
   * @throws IllegalStateException if trying to remove the last variant
   */
  public void removeVariant(int variantIndex) {
    if (variantIndex < 0 || variantIndex >= variants.size()) {
      throw new IndexOutOfBoundsException("Variant index out of range: " + variantIndex);
    }
    if (variants.size() <= 1) {
      throw new IllegalStateException("Cannot remove the last variant");
    }
    variants.remove(variantIndex);
    mistakeCounters.remove(variantIndex);
  }

  /**
   * Check if the given variant index is valid for this variable question.
   *
   * @param variantIndex the index of the variant to check
   * @return true if the index is valid, false otherwise
   */
  public boolean isValidVariantIndex(Integer variantIndex) {
    if (variantIndex == null) {
      return false;
    }
    return variantIndex >= 0 && variantIndex < variants.size();
  }

  /**
   * Check if the variant at the given index can be removed. A variant can be removed if there is
   * more than one variant available.
   *
   * @param variantIndex the index of the variant to check
   * @return true if the variant can be removed, false otherwise
   */
  public boolean canRemoveVariant(Integer variantIndex) {
    if (isValidVariantIndex(variantIndex)) {
      return variants.size() > 1;
    }
    return false;
  }

  /**
   * Check if the given answer is valid for this variable question.
   *
   * @param answer the answer to check
   * @return true if the answer is valid, false otherwise
   */
  public boolean isValidAnswer(Answer answer) {
    return type == answer.getQuestionType();
  }

  /**
   * Increments the mistake counter for a specific variant.
   *
   * @param variantIndex the index of the variant
   * @return true if the mistake counter has reached or exceeded 2, false otherwise
   */
  public boolean incrementMistakeCounter(int variantIndex) {
    if (!isValidVariantIndex(variantIndex)) {
      return false;
    }
    int currentCount = mistakeCounters.get(variantIndex);
    mistakeCounters.set(variantIndex, currentCount + 1);
    return currentCount + 1 >= 2;
  }

  /**
   * Gets the mistake counter for a specific variant.
   *
   * @param variantIndex the index of the variant
   * @return the number of mistakes for this variant, or -1 if the index is invalid
   */
  public int getMistakeCounter(int variantIndex) {
    if (!isValidVariantIndex(variantIndex)) {
      return -1;
    }
    return mistakeCounters.get(variantIndex);
  }

  /**
   * Checks if the mistake counter for a specific variant has reached or exceeded 2.
   *
   * @param variantIndex the index of the variant
   * @return true if the mistake counter has reached or exceeded 2, false otherwise
   */
  public boolean shouldShowAnswer(int variantIndex) {
    return getMistakeCounter(variantIndex) >= 2;
  }
}
