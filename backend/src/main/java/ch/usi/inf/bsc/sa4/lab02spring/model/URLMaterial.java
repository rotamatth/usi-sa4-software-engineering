package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

import java.net.URI;
import java.net.URISyntaxException;

@TypeAlias("urlMaterial")
@Document(collection = "materials")
public class URLMaterial extends Material {
    private final String url;

    @PersistenceCreator
    public URLMaterial(String id, String title, String description, String url) {
        super(id, title, description, "link");
        this.url = url;
    }

    public URLMaterial(String title, String description, String url) {
        super(title, description, "link");
        this.url = url;
    }

    @Override
    public String getContentForDisplay() {
        return url;
    }

    @Override
    public String getContentType() {
        return "url";
    }

    @Override
    public String getPreviewText() {
        return "External link: " + url;
    }

    // URL-specific methods
    public String getDomain() {
        try {
            URI uri = new URI(url);
            return uri.getHost();
        } catch (URISyntaxException e) {
            return "";
        }
    }

    public String getUrl() {
        return url;
    }
}