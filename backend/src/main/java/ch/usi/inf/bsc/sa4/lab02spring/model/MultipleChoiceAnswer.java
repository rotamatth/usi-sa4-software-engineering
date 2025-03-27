package ch.usi.inf.bsc.sa4.lab02spring.model;

import java.util.Set;

public record MultipleChoiceAnswer(Set<Integer> value) implements Answer<Set<Integer>> {
}
