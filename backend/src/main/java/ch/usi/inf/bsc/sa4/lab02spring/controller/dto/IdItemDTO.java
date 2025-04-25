package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Item;

/**
 * DTO representing an item with its basic identifying information.
 *
 * <p>This class is used to transfer data between the server and client.
 *
 * <p>It contains the title, description, icon, and id of an item.
 */
public class IdItemDTO {

  /** Title of the item. */
  private final String title;

  /** Description of the item. */
  private final String description;

  /** Icon associated with the item. */
  private final String icon;

  /** Unique identifier for the item. */
  private final String id;

  /**
   * Constructs an IdItemDTO from a given Item entity.
   *
   * @param item the item entity to extract data from
   */
  public IdItemDTO(Item item) {
    this.title = item.getTitle();
    this.description = item.getDescription();
    this.icon = item.getIcon();
    this.id = item.getId();
  }

  /**
   * Returns the title of the item.
   *
   * @return item title
   */
  public String getTitle() {
    return title;
  }

  /**
   * Returns the description of the item.
   *
   * @return item description
   */
  public String getDescription() {
    return description;
  }

  /**
   * Returns the icon associated with the item.
   *
   * @return item icon
   */
  public String getIcon() {
    return icon;
  }

  /**
   * Returns the unique identifier of the item.
   *
   * @return item ID
   */
  public String getId() {
    return id;
  }
}
