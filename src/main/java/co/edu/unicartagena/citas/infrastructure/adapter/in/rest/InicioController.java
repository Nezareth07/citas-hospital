package co.edu.unicartagena.citas.infrastructure.adapter.in.rest;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Adaptador de entrada: quien abre la raíz del servicio en el navegador
 * es redirigido a la documentación interactiva (Swagger UI) en lugar de recibir un 404.
 * Oculto en OpenAPI porque no forma parte del contrato de la API.
 */
@Hidden
@RestController
public class InicioController {

    @GetMapping("/")
    public ResponseEntity<Void> inicio() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, URI.create("/swagger-ui.html").toString())
                .build();
    }
}
