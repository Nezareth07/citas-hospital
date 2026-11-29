package co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto;

import co.edu.unicartagena.citas.domain.model.EstadoCita;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * DTOs del recurso /citas.
 */
public final class CitaDtos {

    private CitaDtos() {
    }

    @Schema(name = "CitaRequest")
    public record CitaRequest(
            @NotNull Long pacienteId,
            @NotNull Long medicoId,
            @NotNull @Schema(example = "2026-12-15T08:30:00") LocalDateTime fechaHora,
            @NotBlank @Size(max = 255) String motivo) {
    }

    @Schema(name = "CancelarCitaRequest")
    public record CancelarCitaRequest(@NotBlank @Size(max = 255) String motivo) {
    }

    @Schema(name = "CitaResponse")
    public record CitaResponse(
            Long id,
            Long pacienteId,
            Long medicoId,
            LocalDateTime fechaHora,
            String motivo,
            EstadoCita estado,
            String motivoCancelacion,
            LocalDateTime fechaCreacion) {
    }
}
