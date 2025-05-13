package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/**
 * DTO representing a comment.
 *
 */
public class CommentDTO {
  /**
   * The content of the comment.
   */
  private String comment;

    /**
     * Default constructor.
     */
  public CommentDTO() {}

    /**
     * Constructs a CommentDTO with the specified comment.
     *
     * @param comment the content of the comment
     */
  public CommentDTO(String comment) {
    this.comment = comment;
  }

  /**
   * Returns the content of the comment.
   * @return the comment
   */
  public String getComment() {
    return comment;
  }

    /**
     * Sets the content of the comment.
     * @param comment the new comment
     */
  public void setComment(String comment) {
    this.comment = comment;
  }
}
