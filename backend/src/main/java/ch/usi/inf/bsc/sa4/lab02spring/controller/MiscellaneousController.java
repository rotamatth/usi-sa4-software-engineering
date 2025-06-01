package ch.usi.inf.bsc.sa4.lab02spring.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for miscellaneous requests. */
@RestController
@RequestMapping("/other")
@Tag(
    name = "Miscellaneous Controller",
    description = "This is the controller for some uncategorized requests")
public class MiscellaneousController {

  /** Endpoint to get the current date. */
  @GetMapping("/date")
  public LocalDateTime getCurrentDate() {
    return LocalDateTime.now();
  }
}
