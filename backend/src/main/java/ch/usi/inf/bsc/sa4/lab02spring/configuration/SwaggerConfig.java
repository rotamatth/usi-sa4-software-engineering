package ch.usi.inf.bsc.sa4.lab02spring.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
  @Bean
  public OpenAPI customOpenAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("BananaPeel Backend API")
                .version("1.0")
                .description(
                    "This documentation is generated automatically or with @Tag, @Operation and @Schema annotations, none of this is guaranteed to be correct right now, I put those descriptions there as placeholders."));
  }
}
