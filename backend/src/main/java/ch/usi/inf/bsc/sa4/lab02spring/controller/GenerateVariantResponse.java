package ch.usi.inf.bsc.sa4.lab02spring.controller;

import java.util.List;
import java.util.Set;

public class GenerateVariantResponse {
  private String text;
  private List<String> options;
  private Set<Integer> correctSet;
  private Boolean correctBool;

  // No-arg constructor for Jackson
  public GenerateVariantResponse() {}

  // All-args constructor
  public GenerateVariantResponse(
      String text, List<String> options, Set<Integer> correctSet, Boolean correctBool) {
    this.text = text;
    this.options = options;
    this.correctSet = correctSet;
    this.correctBool = correctBool;
  }

  // getters & setters
  public String getText() {
    return text;
  }

  public void setText(String text) {
    this.text = text;
  }

  public List<String> getOptions() {
    return options;
  }

  public void setOptions(List<String> options) {
    this.options = options;
  }

  public Set<Integer> getCorrectSet() {
    return correctSet;
  }

  public void setCorrectSet(Set<Integer> correctSet) {
    this.correctSet = correctSet;
  }

  public Boolean getCorrectBool() {
    return correctBool;
  }

  public void setCorrectBool(Boolean correctBool) {
    this.correctBool = correctBool;
  }
}
