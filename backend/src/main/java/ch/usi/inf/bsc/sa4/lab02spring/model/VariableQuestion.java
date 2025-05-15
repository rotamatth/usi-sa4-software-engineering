package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Represents a question with a number of possible variants. All the variants are of the same type.
 */
public class VariableQuestion {

    /**
     * All the possible variants of the question. These questions are all the same type.
     */
    final List<AbstractQuestion> variants;

    /**
     * The type of the question. All the variants are of this type.
     */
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
     * Creates a new variable question with the given variants and type. Should only be used to reconstruct the object from the database.
     *
     * @param variants the list of variants
     * @param type     the type of the question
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
     * @return the random variant of the question along with its index
     */
    public Pair<Integer, AbstractQuestion> getRandomVariant() {
        if (variants.isEmpty()) {
            throw new IllegalStateException("No variants available");
        }
        int randomIndex = ThreadLocalRandom.current().nextInt(variants.size());
        return Pair.of(randomIndex, variants.get(randomIndex));
    }
}
