package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.service.QuestionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exercises")
public class QuestionController {

  private final QuestionService questionService;

  // constructor injection
  public QuestionController(QuestionService questionService) {
    this.questionService = questionService;
  }
}
