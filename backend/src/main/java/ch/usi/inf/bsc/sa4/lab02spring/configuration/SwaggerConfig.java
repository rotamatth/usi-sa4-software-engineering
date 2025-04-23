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
                    """
                    This documentation is generated automatically or with @Tag, @Operation and @Schema annotations, \
                    none of this is guaranteed to be correct right now, I put those descriptions there as placeholders. \
                    \n \n When creating an endpoint try to add the annotations specifically keeping in mind the interests \
                    of the front-end team because it will be their primary way of getting to know the API. \n \n \
                    You can test with working security here. To do so you can go to the specific endpoint and click \
                    'try it out', then if needed you can give it the body or path parameters and get the response after \
                    clicking execute. \n \n If you prefer Postman you can click the little <u>/v3/api-docs</u> link under \
                    the title that will give you the JSON version of this website that you can then import into Postman \
                    that will automatically create a structured collection. (don't know how to make it work with security \
                    for now)"""));
  }
}
