package co.edu.unicartagena.citas.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentación interactiva de la API (Swagger UI en /swagger-ui.html).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI().info(new Info()
                .title("API de Agendamiento de Citas - Consulta Externa")
                .version("1.0.1")
                .description("Microservicio con arquitectura hexagonal para la E.S.E. Hospital Departamental "
                        + "de Sabanalarga (Atlántico). Trabajo Colaborativo Contextualizado - Universidad de Cartagena.")
                .contact(new Contact().name("Nezareth Niño")));
    }
}
