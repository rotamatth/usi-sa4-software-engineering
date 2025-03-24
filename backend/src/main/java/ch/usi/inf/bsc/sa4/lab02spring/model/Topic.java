package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.TopicDTO;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;
import java.util.Optional;

@Document(collection = "topics")
public class Topic {
    @Id
    private String id;
    private final String name;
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
     * Search within items of this topic for an item with provided id and return it if it exists.
     *
     * @param itemId the id of the item to return.
     * @return the item with the given id, if it exists.
     */
    public Optional<Item> getItemById(String itemId) {
        return items.stream().filter(item -> item.getId().equals(itemId)).findFirst();
    }
}
