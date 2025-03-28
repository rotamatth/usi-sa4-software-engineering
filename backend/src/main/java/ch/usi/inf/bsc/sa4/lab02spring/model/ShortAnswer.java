package ch.usi.inf.bsc.sa4.lab02spring.model;

import java.util.Set;

public record ShortAnswer(Set<String> value, String originalText) implements Answer<Set<String>> {
    public ShortAnswer(String originalText) {
        // sets the value of the answer to the set of unique words found in the original text submitted by user
        this(Set.of(originalText.split("\\s+")), originalText);
    }
}
