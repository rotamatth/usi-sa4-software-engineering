package ch.usi.inf.bsc.sa4.lab02spring.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuration class to set up CORS (Cross-Origin Resource Sharing) for the application. This
 * allows the application to accept requests from different origins, specifically from
 * http://localhost:3000 in this case.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
  @Value("${banana.frontend.url}")
  private String frontendURL;

  /**
   * Configures CORS settings for the application.
   *
   * @return a WebMvcConfigurer instance with CORS settings applied.
   */
  @Bean
  public WebMvcConfigurer corsConfigurer() {
    return new WebMvcConfigurer() {
      @Override
      public void addCorsMappings(CorsRegistry registry) {
        registry
            .addMapping("/**")
            .allowedOrigins(frontendURL)
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
            .allowedHeaders("*")
            .allowCredentials(true);
      }
    };
  }
}
