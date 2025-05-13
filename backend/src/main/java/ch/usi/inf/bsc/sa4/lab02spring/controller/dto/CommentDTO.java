package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

public class CommentDTO {
  private String comment;

  public CommentDTO() {}

  public CommentDTO(String comment) {
    this.comment = comment;
  }

  public String getComment() {
    return comment;
  }

  public void setComment(String comment) {
    this.comment = comment;
  }
}
