package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import ch.usi.inf.bsc.sa4.lab02spring.service.AttemptService;
import ch.usi.inf.bsc.sa4.lab02spring.service.StatisticService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The AttemptController class handles HTTP requests related to attempts. It provides endpoints for
 * retrieving, creating, and managing user attempts.
 */
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/attempts")
@Tag(
    name = "Attempt Controller",
    description = "Endpoints for retrieving, creating, and managing user attempts")
public class AttemptController {

  /** The AttemptService instance for managing attempts. */
  private final AttemptService attemptService;

  /** The StatisticService instance for managing user statistics. */
  private final StatisticService statisticService;

  /**
   * Constructor for AttemptController. Used by Spring Boot to inject dependencies.
   *
   * @param attemptService the attempt service
   * @param statisticService the statistic service
   */
  @Autowired
  public AttemptController(AttemptService attemptService, StatisticService statisticService) {
    this.attemptService = attemptService;
    this.statisticService = statisticService;
  }

  /**
   * Retrieves an attempt by its ID.
   *
   * @param attemptid the ID of the attempt
   * @return 200 OK with the attempt data, or 404 Not Found if not found
   */
  @GetMapping("/{attemptid}")
  @Operation(
      summary = "Get attempt by ID",
      description = "Retrieves an attempt based on its unique identifier.")
  public ResponseEntity<AttemptDTO> getAttempt(@PathVariable String attemptid) {
    return ResponseEntity.of(this.attemptService.getByAttemptId(attemptid).map(AttemptDTO::new));
  }

  /**
   * Retrieves all attempts made by a specific user.
   *
   * @param userid the ID of the user
   * @return a list of attempts made by the user
   */
  @GetMapping("/myattempts/{userid}")
  @Operation(
      summary = "Get all attempts by an user",
      description = "Returns all attempts made by the user with the given ID.")
  public List<AttemptDTO> getAttempts(@PathVariable String userid) {
    final List<Attempt> attempts = this.attemptService.getByUserId(userid);
    return attempts.stream().map(AttemptDTO::new).toList();
  }

  /**
   * Retrieves all student attempts in the system.
   *
   * @return a list of all attempts
   */
  @GetMapping("/stuattempts")
  @Operation(
      summary = "Get all student attempts",
      description = "Retrieves a list of all attempts in the system.")
  public List<AttemptDTO> getStuAttempts() {
    final List<Attempt> attempts = this.attemptService.getAllAttempts();
    return attempts.stream().map(AttemptDTO::new).toList();
  }

  /**
   * Creates a new attempt.
   *
   * @param createAttemptDTO the attempt data
   * @return 200 OK with the created attempt, or 404 if creation fails
   */
  @PostMapping
  @Operation(
      summary = "Create a new attempt",
      description = "Creates and saves a new attempt. Updates user statistics on success.")
  public ResponseEntity<AttemptDTO> createAttempt(@RequestBody CreateAttemptDTO createAttemptDTO) {
    return processAttemptCreation(createAttemptDTO);
  }

  /**
   * Submits a new attempt.
   *
   * @param dto the attempt data
   * @return 200 OK with the submitted attempt, or 404 if submission fails
   */
  @PostMapping("/submit")
  @Operation(
      summary = "Submit a new attempt",
      description = "Submits and saves a new attempt. Updates user statistics on success.")
  public ResponseEntity<AttemptDTO> submitAttempt(@RequestBody CreateAttemptDTO dto) {
    return processAttemptCreation(dto);
  }

  /**
   * Processes attempt creation, updates statistics and builds the response.
   *
   * @param dto the attempt data transfer object
   * @return ResponseEntity containing the created attempt or not found status
   */
  private ResponseEntity<AttemptDTO> processAttemptCreation(CreateAttemptDTO dto) {
    final Optional<Attempt> attempt = attemptService.createAttempt(dto);

    if (attempt.isEmpty()) {
      return ResponseEntity.notFound().build();
    } else {
      final Attempt actualAttempt = attempt.get();
      this.statisticService.updateStatistics(actualAttempt.getUserid());
      this.statisticService.updateExerciseStatistics(actualAttempt.getExerciseid());
      return ResponseEntity.of(attempt.map(AttemptDTO::new));
    }
  }
}
