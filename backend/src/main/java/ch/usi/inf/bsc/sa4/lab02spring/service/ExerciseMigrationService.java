package ch.usi.inf.bsc.sa4.lab02spring.service;

import ch.usi.inf.bsc.sa4.lab02spring.model.QuestionSlots;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ExerciseMigrationService
        implements ApplicationListener<ContextRefreshedEvent> {

    private final ExerciseRepository repo;
    public ExerciseMigrationService(ExerciseRepository repo) {
        this.repo = repo;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        repo.findAll().stream()
                .filter(e -> e.getQuestionSlots() == null || e.getQuestionSlots().isEmpty())
                .forEach(e -> {
                    List<QuestionSlots> slots = e.getQuestions().stream()
                            .map(q -> {
                                QuestionSlots slot = new QuestionSlots();
                                slot.setVariants(List.of(q));
                                return slot;
                            })
                            .collect(Collectors.toList());
                    e.setQuestionSlots(slots);
                    repo.save(e);
                });
    }
}