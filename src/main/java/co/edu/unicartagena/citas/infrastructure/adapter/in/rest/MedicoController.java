package co.edu.unicartagena.citas.infrastructure.adapter.in.rest;

import co.edu.unicartagena.citas.application.port.in.GestionarMedicoUseCase;
import co.edu.unicartagena.citas.domain.model.Especialidad;
import co.edu.unicartagena.citas.domain.model.Medico;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.MedicoDtos.ActualizarMedicoRequest;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.MedicoDtos.CambiarEstadoMedicoRequest;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.MedicoDtos.MedicoRequest;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.MedicoDtos.MedicoResponse;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.mapper.RestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/medicos")
@Tag(name = "Médicos", description = "Registro y gestión de médicos de consulta externa")
public class MedicoController {

    private final GestionarMedicoUseCase useCase;

    public MedicoController(GestionarMedicoUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @Operation(summary = "Registrar un médico")
    public ResponseEntity<MedicoResponse> registrar(@Valid @RequestBody MedicoRequest request) {
        Medico creado = useCase.registrar(RestMapper.toDomain(request));
        return ResponseEntity.created(URI.create("/api/v1/medicos/" + creado.getId()))
                .body(RestMapper.toResponse(creado));
    }

    @GetMapping
    @Operation(summary = "Listar médicos (filtro opcional por especialidad)")
    public List<MedicoResponse> listar(@RequestParam(required = false) Especialidad especialidad) {
        return useCase.listar(especialidad).stream().map(RestMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un médico por id")
    public MedicoResponse obtener(@PathVariable Long id) {
        return RestMapper.toResponse(useCase.obtener(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de un médico")
    public MedicoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarMedicoRequest r) {
        return RestMapper.toResponse(useCase.actualizar(id, r.nombres(), r.apellidos(), r.especialidad()));
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Activar o inactivar un médico")
    public MedicoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambiarEstadoMedicoRequest r) {
        return RestMapper.toResponse(useCase.cambiarEstado(id, r.activo()));
    }
}
