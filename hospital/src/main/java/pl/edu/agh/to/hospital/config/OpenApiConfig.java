package pl.edu.agh.to.hospital.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hospitalOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Przychodnia – REST API")
                        .version("1.0")
                        .description("""
                                API do zarządzania zasobami przychodni: pacjentami, lekarzami i gabinetami.

                                Błędy zwracane są w formacie Problem Details (`application/problem+json`) – \
                                przyczyna niepowodzenia znajduje się w polu `detail`.
                                """));
    }
}