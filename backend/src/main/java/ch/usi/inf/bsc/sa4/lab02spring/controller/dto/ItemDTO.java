package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Item;

/**
 * Base DTO representing a generic item. Contains shared fields like ID, title, description, and
 * icon.
 */
public class ItemDTO {

  /** Unique identifier for the item. */
  private final String id;

  /** Title of the item. */
  private final String title;

  /** Description of the item. */
  private final String description;

  /** Icon associated with the item. */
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
   * Constructs an ItemDTO from params.
   *
   * @param id
   * @param title
   * @param description
   * @param icon
   */
  public ItemDTO(String id, String title, String description, String icon) {
    this.id = id;
    this.title = title;
    this.description = description;
    this.icon = icon;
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
