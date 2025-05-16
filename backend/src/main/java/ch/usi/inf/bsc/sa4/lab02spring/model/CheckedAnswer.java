package ch.usi.inf.bsc.sa4.lab02spring.model;

public class CheckedAnswer {

  private boolean correct;

  private String aiThoughtProcess;

  public CheckedAnswer(boolean correctness, String aiThoughtProcess) {
    this.correct = correctness;
    this.aiThoughtProcess = aiThoughtProcess;
  }

  public void setCorrect(boolean correct) {
    this.correct = correct;
  }

  public boolean isCorrect() {
    return this.correct;
  }

  public void setAiThoughtProcess(String aiThoughtProcess) {
    this.aiThoughtProcess = aiThoughtProcess;
  }

  public String getAiThoughtProcess() {
    return this.aiThoughtProcess;
  }
}
