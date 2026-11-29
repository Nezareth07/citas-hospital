package co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Formato uniforme de error que devuelve la API.
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String mensaje,
        String path,
        List<String> detalles) {
}
