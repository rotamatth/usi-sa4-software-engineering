package ch.usi.inf.bsc.sa4.lab02spring.model;

/**
 * Represents a checked answer with correctness status and AI feedback.
 * Used to store the evaluation results of student responses.
 */
public class CheckedAnswer {

  /**
   * Flag indicating whether the answer is correct.
   */
  private boolean correct;

  /**
   * The AI system's explanation of how it evaluated the answer.
   */
  private String aiThoughtProcess;

  /**
   * Creates a new checked answer with correctness and AI feedback.
   *
   * @param correctness      whether the answer is correct
   * @param aiThoughtProcess explanation from the AI system
   */
  public CheckedAnswer(boolean correctness, String aiThoughtProcess) {
    this.correct = correctness;
    this.aiThoughtProcess = aiThoughtProcess;
  }

  /**
   * Sets whether this answer is correct.
   *
   * @param correct true if answer is correct, false otherwise
   */
  public void setCorrect(boolean correct) {
    this.correct = correct;
  }

  /**
   * Returns whether this answer is correct.
   *
   * @return true if answer is correct, false otherwise
   */
  public boolean isCorrect() {
    return this.correct;
  }

  /**
   * Sets the AI system's explanation for the evaluation.
   *
   * @param aiThoughtProcess the AI feedback to set
   */
  public void setAiThoughtProcess(String aiThoughtProcess) {
    this.aiThoughtProcess = aiThoughtProcess;
  }

  /**
   * Returns the AI system's explanation for the evaluation.
   *
   * @return the AI feedback string
   */
  public String getAiThoughtProcess() {
    return this.aiThoughtProcess;
  }
}
