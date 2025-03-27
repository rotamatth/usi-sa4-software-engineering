package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Item;

public class ItemDTO {
    private final String title;
    private final String description;
    private final String icon;

    public ItemDTO(Item item) {
        this.title = item.getTitle();
        this.description = item.getDescription();
        this.icon = item.getIcon();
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
