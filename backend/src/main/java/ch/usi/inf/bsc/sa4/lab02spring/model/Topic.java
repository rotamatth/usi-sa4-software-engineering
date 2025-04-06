package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.Optional;

@Document(collection = "topics")
public class Topic {
    @Id
    private String id;
    private final String name;
    @DBRef
    private List<Item> items;

    @PersistenceConstructor
    public Topic(String id, String name, List<Item> items) {
        this.id = id;
        this.name = name;
        this.items = items;
    }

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

    public List<Item> getItems() {return items;}

    /**
     * Return the item at given index if it exists.
     *
     * @param itemIndex the index of the item to return.
     * @return the item at index, if it exists.
     */
    public Optional<Item> itemAtIndex(int itemIndex) {
        try {
            return Optional.of(items.get(itemIndex));
        } catch (IndexOutOfBoundsException e) {
            return Optional.empty();
        }
    }

    /**
     * Adds a new exercise to the topic.
     *
     * @param newExercise the exercise to add.
     * @spec.requires <code>newExercise != null</code>
     * @spec.requires <code>newExercise.id != null</code> (the exercise has been initialized using exerciseService and persisted in the database)
     * @spec.modifies this
     */
    public void addExercise(Exercise newExercise) {
        items.add(newExercise);
    }

    public void addMaterial(Material newMaterial) { items.add(newMaterial); }
}
