package ch.usi.inf.bsc.sa4.lab02spring.model;

public class CheckedAnswer {

  private boolean correctness;

  private String aiThoughtProcess;

  public CheckedAnswer(boolean correctness, String aiThoughtProcess) {
    this.correctness = correctness;
    this.aiThoughtProcess = aiThoughtProcess;
  }

  public void setCorrectness(boolean correctness) {
    this.correctness = correctness;
  }

  public boolean getCorrectness() {
    return this.correctness;
  }

  public void setAiThoughtProcess(String aiThoughtProcess) {
    this.aiThoughtProcess = aiThoughtProcess;
  }

  public String getAiThoughtProcess() {
    return this.aiThoughtProcess;
  }
}
