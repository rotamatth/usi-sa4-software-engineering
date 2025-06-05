package ch.usi.inf.bsc.sa4.lab02spring.model;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;

/**
 * Abstract base class for shared item properties such as title, description, and icon. This is
 * extended by concrete entities like Exercise and Material.
 */
@Schema(description = "Base entity representing an item with a title, description, and icon.")
public class Item {

  /** The id of the item object */
  @Id
  @Schema(description = "Unique identifier of the item")
  private String id;

  // moodle inspired
  /** The title of the item object */
  @Schema(description = "Title of the item")
  private String title;

  /** The description of the item object */
  @Schema(description = "Description of the item")
  private String description;

  /** The icon of the item */
  @Schema(description = "Icon URL or identifier associated with the item")
  private String icon;

  /** The ID of a topic associated with the item */
  private String topicid;

  // private Boolean active; //idea

  /**
   * Constructor used by MongoDB.
   *
   * @param id the item's unique identifier
   * @param title the title of the item
   * @param description the description of the item
   * @param icon the icon associated with the item
   * @param topicid the ID of the topic associated with the item
   */
  @PersistenceConstructor
  public Item(String id, String title, String description, String icon, String topicid) {
    this.id = id;
    this.title = title;
    this.description = description;
    this.icon = icon;
    this.topicid = topicid;
  }

  /**
   * Constructor for creating a new item (ID is assigned later).
   *
   * @param title the title of the item
   * @param description the description of the item
   * @param icon the icon associated with the item
   * @param topicid the ID of the topic associated with the item
   */
  public Item(String title, String description, String icon, String topicid) {
    this.title = title;
    this.description = description;
    this.icon = icon;
    this.topicid = topicid;
  }

  public String getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public String getIcon() {
    return icon;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public void setIcon(String icon) {
    this.icon = icon;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getTopicid() {
    return topicid;
  }

  public void setTopicid(String topicid) {
    this.topicid = topicid;
  }
}
