package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Item;

/**
 * Base DTO representing a generic item. Contains shared fields like ID, title, description, and
 * icon.
 */
public class ItemDTO {
  private final String id;
  private final String title;
  private final String description;
  private final String icon;

  /**
   * Constructs an ItemDTO from a given Item entity.
   *
   * @param item the item entity to convert
   */
  public ItemDTO(Item item) {
    this.id = item.getId();
    this.title = item.getTitle();
    this.description = item.getDescription();
    this.icon = item.getIcon();
  }

  /**
   * Returns the unique identifier of the item.
   *
   * @return item ID
   */
  public String getId() {
    return id;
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
}
