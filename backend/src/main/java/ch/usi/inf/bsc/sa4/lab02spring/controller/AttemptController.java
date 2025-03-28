package ch.usi.inf.bsc.sa4.lab02spring.controller;

import java.util.List;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateAttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.AttemptDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.service.AttemptService;
import java.util.List;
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
    public ResponseEntity<AttemptDTO> getAttempt(@PathVariable String attemptid) {
        return ResponseEntity.of(this.attemptService.getByAttemptId(attemptid).map(AttemptDTO::new));

    }

    @GetMapping("/myattempts/{userid}")
    public List<AttemptDTO> getAttempts(@PathVariable String userid) {
        var attempts = this.attemptService.getByUserId(userid);
        return attempts.stream().map(AttemptDTO::new).toList();
    }

    @GetMapping("/stuattempts")
    public List<AttemptDTO> getStuAttempts() {
        var attempts = this.attemptService.getAllAttempts();
        return attempts.stream().map(AttemptDTO::new).toList();
    }

    /**
     * Adds a new attempt.
     *
     * @param createAttemptDTO the information needed to create a attempt.
     * @return a 200 OK with the newly created attempt DTO.
     * @spec.modifies the list of attempts in the system.
     * @spec.requires nothing
     */
    @PostMapping
    public AttemptDTO createAttempt(@RequestBody CreateAttemptDTO createAttemptDTO) {
        return new AttemptDTO(attemptService.createAttempt(createAttemptDTO));
    }

}

