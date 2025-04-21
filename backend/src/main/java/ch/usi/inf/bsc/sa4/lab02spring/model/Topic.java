package ch.usi.inf.bsc.sa4.lab02spring.model;

import java.util.List;
import java.util.Optional;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

/** Represents a topic that groups exercises and materials under a common theme or subject. */
@Document(collection = "topics")
public class Topic {
  @Id private String id;
  private final String name;

  @DBRef(lazy = true)
  private List<Item> items;

  /**
   * Constructor used by the persistence layer to rehydrate the object.
   *
   * @param id the ID of the topic
   * @param name the name of the topic
   * @param items the list of exercises and materials in this topic
   */
  @PersistenceConstructor
  public Topic(String id, String name, List<Item> items) {
    this.id = id;
    this.name = name;
    this.items = items;
  }

  /**
   * Creates a new Topic instance without an ID (useful for new entries).
   *
   * @param name the name of the topic
   * @param items the list of exercises and materials associated with the topic
   */
  public Topic(String name, List<Item> items) {
    this.name = name;
    this.items = items;
  }

  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public List<Item> getItems() {
    return items;
  }

  /**
   * Return the item at given index if it exists.
   *
   * @param itemIndex the index of the item to return.
   * @return the item at index, if it exists.
   */
  public Optional<Item> itemAtIndex(int itemIndex) {
    if(itemIndex < 0 || itemIndex >= items.size()) {
        return Optional.empty();
        } else {
        return Optional.of(items.get(itemIndex));
    }
  }

  /**
   * Adds a new exercise to the topic.
   *
   * @param newExercise the exercise to add.
   * @spec.requires <code>newExercise != null</code>
   * @spec.requires <code>newExercise.id != null</code> (the exercise has been initialized using
   *     exerciseService and persisted in the database)
   * @spec.modifies this
   */
  public void addExercise(Exercise newExercise) {
    items.add(newExercise);
  }

  /**
   * Adds a new material to the topic.
   *
   * @param newMaterial the material to add
   */
  public void addMaterial(Material newMaterial) {
    items.add(newMaterial);
  }
}
