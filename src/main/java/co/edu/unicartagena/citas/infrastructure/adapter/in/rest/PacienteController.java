package co.edu.unicartagena.citas.infrastructure.adapter.in.rest;

import co.edu.unicartagena.citas.application.port.in.GestionarPacienteUseCase;
import co.edu.unicartagena.citas.domain.model.Paciente;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.PacienteDtos.ActualizarPacienteRequest;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.PacienteDtos.PacienteRequest;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.PacienteDtos.PacienteResponse;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.mapper.RestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Adaptador de entrada REST para pacientes. Solo traduce HTTP <-> caso de uso.
 */
@RestController
@RequestMapping("/api/v1/pacientes")
@Tag(name = "Pacientes", description = "Registro y gestión de pacientes")
public class PacienteController {

    private final GestionarPacienteUseCase useCase;

    public PacienteController(GestionarPacienteUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @Operation(summary = "Registrar un paciente")
    public ResponseEntity<PacienteResponse> registrar(@Valid @RequestBody PacienteRequest request) {
        Paciente creado = useCase.registrar(RestMapper.toDomain(request));
        return ResponseEntity.created(URI.create("/api/v1/pacientes/" + creado.getId()))
                .body(RestMapper.toResponse(creado));
    }

    @GetMapping
    @Operation(summary = "Listar pacientes")
    public List<PacienteResponse> listar() {
        return useCase.listar().stream().map(RestMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un paciente por id")
    public PacienteResponse obtener(@PathVariable Long id) {
        return RestMapper.toResponse(useCase.obtener(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de contacto de un paciente")
    public PacienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarPacienteRequest r) {
        return RestMapper.toResponse(useCase.actualizar(id, r.nombres(), r.apellidos(), r.telefono(), r.email()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un paciente sin citas programadas")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        useCase.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
