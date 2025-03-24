package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Item;

public record ItemDTO(String id, String title, String description, String icon) {
    public ItemDTO(Item item) {
        this(item.getId(), item.getTitle(), item.getDescription(), item.getIcon());
    }
}
