package ch.usi.inf.bsc.sa4.lab02spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * This is the main class for the Spring Boot application. It contains the main method that starts
 * the application.
 */
@SpringBootApplication
public class Lab02SpringApplication {

  /**
   * The main method that starts the Spring Boot application.
   *
   * @param args command line arguments
   */
  public static void main(String[] args) {
    Path path = Paths.get("/etc/db.properties");
    System.out.println("Exists: " + Files.exists(path));
    System.out.println("Import config: " + System.getProperty("spring.config.import"));
    SpringApplication.run(Lab02SpringApplication.class, args);
  }
}
