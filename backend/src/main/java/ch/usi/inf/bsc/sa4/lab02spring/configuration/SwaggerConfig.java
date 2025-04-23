package ch.usi.inf.bsc.sa4.lab02spring.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger configuration class to set up OpenAPI documentation for the application.
 *
 * <p>This class configures the OpenAPI documentation for the BananaPeel Backend API, including
 * title, version, and description.
 */
@Configuration
public class SwaggerConfig {

  /**
   * Creates an OpenAPI bean with custom configuration for the API documentation.
   *
   * @return an OpenAPI instance with the specified title, version, and description.
   */
  @Bean
  public OpenAPI customOpenAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("BananaPeel Backend API")
                .version("1.0")
                .description(
                    "This documentation is generated automatically or with @Tag, @Operation and @Schema annotations"));
  }
}
