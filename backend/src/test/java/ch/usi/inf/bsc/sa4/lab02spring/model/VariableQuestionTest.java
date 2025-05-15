package ch.usi.inf.bsc.sa4.lab02spring.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.usi.inf.bsc.sa4.lab02spring.utils.QuestionType;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.data.util.Pair;

class VariableQuestionTest {

  @Test
  void testConstructorWithInitialQuestion() {
    AbstractQuestion<Boolean, Boolean> initialQuestion =
        new TrueFalseQuestion("Is Java fun?", true);
    VariableQuestion variableQuestion = new VariableQuestion(initialQuestion);

    assertEquals(1, variableQuestion.getVariantCount());
    assertEquals(initialQuestion, variableQuestion.getOriginalVariant());
    assertEquals(QuestionType.TRUE_FALSE, variableQuestion.getQuestionType());
  }

  @Test
  void testConstructorWithNullInitialQuestion() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              AbstractQuestion<Boolean, Boolean> nullQuestion = null;
              new VariableQuestion(nullQuestion);
            });
    assertEquals("Initial question cannot be null", exception.getMessage());
  }

  @Test
  void testAddVariant() {
    AbstractQuestion<Boolean, Boolean> initialQuestion =
        new TrueFalseQuestion("Is Java fun?", true);
    VariableQuestion variableQuestion = new VariableQuestion(initialQuestion);

    AbstractQuestion<Boolean, Boolean> newVariant =
        new TrueFalseQuestion("Is Spring powerful?", true);
    int index = variableQuestion.addVariant(newVariant);

    assertEquals(1, index);
    assertEquals(2, variableQuestion.getVariantCount());
    assertEquals(newVariant, variableQuestion.getVariant(index));
  }

  @Test
  void testAddVariantWithDifferentType() {
    AbstractQuestion<Boolean, Boolean> initialQuestion =
        new TrueFalseQuestion("Is Java fun?", true);
    VariableQuestion variableQuestion = new VariableQuestion(initialQuestion);

    AbstractQuestion<Set<Integer>, List<Integer>> invalidVariant =
        new MultipleChoiceQuestion("Choose the correct options", List.of("A", "B", "C"), Set.of(1));
    assertThrows(IllegalArgumentException.class, () -> variableQuestion.addVariant(invalidVariant));
  }

  @Test
  void testGetRandomVariant() {
    AbstractQuestion<Boolean, Boolean> question1 = new TrueFalseQuestion("Is Java fun?", true);
    AbstractQuestion<Boolean, Boolean> question2 =
        new TrueFalseQuestion("Is Spring powerful?", true);
    VariableQuestion variableQuestion = new VariableQuestion(question1);
    variableQuestion.addVariant(question2);

    Pair<Integer, AbstractQuestion> randomVariant = variableQuestion.getRandomVariant();
    assertNotNull(randomVariant);
    assertTrue(randomVariant.getFirst() >= 0 && randomVariant.getFirst() < 2);
    assertTrue(randomVariant.getSecond() == question1 || randomVariant.getSecond() == question2);
  }

  @Test
  void testRemoveVariant() {
    AbstractQuestion<Boolean, Boolean> question1 = new TrueFalseQuestion("Is Java fun?", true);
    AbstractQuestion<Boolean, Boolean> question2 =
        new TrueFalseQuestion("Is Spring powerful?", true);
    VariableQuestion variableQuestion = new VariableQuestion(question1);
    variableQuestion.addVariant(question2);

    variableQuestion.removeVariant(1);
    assertEquals(1, variableQuestion.getVariantCount());
    assertEquals(question1, variableQuestion.getOriginalVariant());
  }

  @Test
  void testRemoveLastVariant() {
    AbstractQuestion<Boolean, Boolean> question = new TrueFalseQuestion("Is Java fun?", true);
    VariableQuestion variableQuestion = new VariableQuestion(question);

    assertThrows(IllegalStateException.class, () -> variableQuestion.removeVariant(0));
  }

  @Test
  void testGetAllVariants() {
    AbstractQuestion<Boolean, Boolean> question1 = new TrueFalseQuestion("Is Java fun?", true);
    AbstractQuestion<Boolean, Boolean> question2 =
        new TrueFalseQuestion("Is Spring powerful?", true);
    VariableQuestion variableQuestion = new VariableQuestion(question1);
    variableQuestion.addVariant(question2);

    List<AbstractQuestion> variants = variableQuestion.getAllVariants();
    assertEquals(2, variants.size());
    assertTrue(variants.contains(question1));
    assertTrue(variants.contains(question2));
  }
}
