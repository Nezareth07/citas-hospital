package co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto;

import co.edu.unicartagena.citas.domain.model.TipoDocumento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTOs (objetos de transferencia JSON) del recurso /pacientes.
 */
public final class PacienteDtos {

    private PacienteDtos() {
    }

    @Schema(name = "PacienteRequest")
    public record PacienteRequest(
            @NotNull TipoDocumento tipoDocumento,
            @NotBlank @Size(min = 4, max = 15) String numeroDocumento,
            @NotBlank @Size(max = 80) String nombres,
            @NotBlank @Size(max = 80) String apellidos,
            @NotNull @Past LocalDate fechaNacimiento,
            @NotBlank @Pattern(regexp = "^\\d{7,10}$", message = "debe tener entre 7 y 10 dígitos") String telefono,
            @Email @Size(max = 120) String email) {
    }

    @Schema(name = "ActualizarPacienteRequest")
    public record ActualizarPacienteRequest(
            @NotBlank @Size(max = 80) String nombres,
            @NotBlank @Size(max = 80) String apellidos,
            @NotBlank @Pattern(regexp = "^\\d{7,10}$", message = "debe tener entre 7 y 10 dígitos") String telefono,
            @Email @Size(max = 120) String email) {
    }

    @Schema(name = "PacienteResponse")
    public record PacienteResponse(
            Long id,
            TipoDocumento tipoDocumento,
            String numeroDocumento,
            String nombres,
            String apellidos,
            LocalDate fechaNacimiento,
            String telefono,
            String email) {
    }
}
