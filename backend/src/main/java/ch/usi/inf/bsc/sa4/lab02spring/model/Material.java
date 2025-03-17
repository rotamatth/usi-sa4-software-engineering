package ch.usi.inf.bsc.sa4.lab02spring.model;

public class Material extends Item {
    private String content; // to be determined how to implement different types of material contents

    public Material(String id, String title, String description, String content) {
        super(id, title, description, "");
        this.content = content;
    }

    /**
     * @return content of the material
     */
    public String getContent() {
        return content;
    }
}
