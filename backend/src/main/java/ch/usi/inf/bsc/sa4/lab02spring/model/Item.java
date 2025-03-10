package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.Id;

public abstract class Item {
    @Id
    private String id;
    // moodle inspired
    private String title;
    private String description;
    private String icon;
  //private Boolean active; //idea

    public Item(String id, String title, String description) {
        this.id = id;
        this.title = title;
        this.description = description;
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
}
