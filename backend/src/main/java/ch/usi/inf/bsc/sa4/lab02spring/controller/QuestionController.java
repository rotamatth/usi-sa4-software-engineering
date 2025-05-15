package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.model.AbstractQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.MultipleChoiceQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.TrueFalseQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.model.VariableQuestion;
import ch.usi.inf.bsc.sa4.lab02spring.service.QuestionService;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exercises")
public class QuestionController {

  private final QuestionService questionService;

  // constructor injection
  public QuestionController(QuestionService questionService) {
    this.questionService = questionService;
  }

  @PostMapping("/{eid}/questions/{idx}/variants/generate")
  public ResponseEntity<GenerateVariantResponse> generateVariant(
      @PathVariable("eid") String eid, @PathVariable("idx") int idx) {

    Optional<VariableQuestion> maybeVq = questionService.generateVariant(eid, idx);
    if (maybeVq.isEmpty()) {
      return ResponseEntity.notFound().build();
    }

    VariableQuestion vq = maybeVq.get();
    AbstractQuestion<?, ?> orig = vq.getOriginalVariant();

    GenerateVariantResponse resp = new GenerateVariantResponse();
    resp.setText(orig.getText());

    if (orig instanceof MultipleChoiceQuestion mc) {
      resp.setOptions(mc.getOptions());
      resp.setCorrectSet(mc.getCorrectAnswerValue());
    } else if (orig instanceof TrueFalseQuestion tf) {
      resp.setCorrectBool(tf.getCorrectAnswerValue());
    }

    return new ResponseEntity<>(resp, HttpStatus.CREATED);
  }
}
