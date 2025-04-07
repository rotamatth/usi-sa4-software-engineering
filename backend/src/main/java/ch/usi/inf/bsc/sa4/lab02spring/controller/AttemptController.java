package ch.usi.inf.bsc.sa4.lab02spring.controller;

import java.util.List;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.service.AttemptService;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateFeedbackDTO;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * The controller for attempts.
 */
@RestController
@RequestMapping("/attempts")
@Tag(name="Attempt Controller", description = "Everything that has to do with getting, creating and changing attempts")
public class AttemptController {
    private AttemptService attemptService;
    @Autowired
    public AttemptController(AttemptService attemptService) {
        this.attemptService = attemptService;
    }

    /**
     * Returns the attempt dto with the given id.
     *
     * @param attemptid a path variable containing the attempt's id.
     * @return a 200 OK if the attempt exists, a 404 NOT FOUND otherwise.
     */
    @GetMapping("/{attemptid}")
    @Operation(
            summary = "Returns the attempt dto with the given id",
            description = "Returns the attempt dto with the given id."
    )
    public ResponseEntity<AttemptDTO> getAttempt(@PathVariable String attemptid) {
        return ResponseEntity.of(this.attemptService.getByAttemptId(attemptid).map(AttemptDTO::new));

    }

    @GetMapping("/myattempts/{userid}")
    @Operation(
            summary = "Returns the attempts of user of userid",
            description = "Returns the attempts of user of userid."
    )
    public List<AttemptDTO> getAttempts(@PathVariable String userid) {
        var attempts = this.attemptService.getByUserId(userid);
        return attempts.stream().map(AttemptDTO::new).toList();
    }

    @GetMapping("/stuattempts")
    @Operation(
            summary = "gets all attempts i guess",
            description = "gets all attempts i guess"
    )
    public List<AttemptDTO> getStuAttempts() {
        var attempts = this.attemptService.getAllAttempts();
        return attempts.stream().map(AttemptDTO::new).toList();
    }

    /**
     * Adds a new attempt.
     *
     * @param createAttemptDTO the information needed to create an attempt.
     * @return a 200 OK with data of the newly created attempt if attempt data is valid, 404 otherwise.
     * @spec.modifies the list of attempts in the system.
     * @spec.requires nothing
     */
    @PostMapping
    @Operation(
            summary = "Adds a new attempt",
            description = "Adds a new attempt."
    )
    public ResponseEntity<AttemptDTO> createAttempt(@RequestBody CreateAttemptDTO createAttemptDTO) {
        return ResponseEntity.of(
                attemptService
                        .createAttempt(createAttemptDTO)
                        .map(AttemptDTO::new)
        );
    }

    @PostMapping("/{id}/addFeedback")
    public ResponseEntity<AttemptDTO> createFeedback(@PathVariable String id, @RequestBody CreateFeedbackDTO createFeedbackDTO) {
        return ResponseEntity.of(attemptService.createFeedback(id, createFeedbackDTO).map(AttemptDTO::new));

    }
}

