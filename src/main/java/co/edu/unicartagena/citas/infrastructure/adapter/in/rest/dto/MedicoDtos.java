package co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto;

import co.edu.unicartagena.citas.domain.model.Especialidad;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTOs del recurso /medicos.
 */
public final class MedicoDtos {

    private MedicoDtos() {
    }

    @Schema(name = "MedicoRequest")
    public record MedicoRequest(
            @NotBlank @Size(max = 20) String registroMedico,
            @NotBlank @Size(max = 80) String nombres,
            @NotBlank @Size(max = 80) String apellidos,
            @NotNull Especialidad especialidad) {
    }

    @Schema(name = "ActualizarMedicoRequest")
    public record ActualizarMedicoRequest(
            @NotBlank @Size(max = 80) String nombres,
            @NotBlank @Size(max = 80) String apellidos,
            @NotNull Especialidad especialidad) {
    }

    @Schema(name = "CambiarEstadoMedicoRequest")
    public record CambiarEstadoMedicoRequest(@NotNull Boolean activo) {
    }

    @Schema(name = "MedicoResponse")
    public record MedicoResponse(
            Long id,
            String registroMedico,
            String nombres,
            String apellidos,
            Especialidad especialidad,
            boolean activo) {
    }
}
