package co.edu.unicartagena.citas.infrastructure.adapter.in.rest;

import co.edu.unicartagena.citas.application.port.in.ConsultarCitaUseCase;
import co.edu.unicartagena.citas.application.port.in.GestionarEstadoCitaUseCase;
import co.edu.unicartagena.citas.application.port.in.ProgramarCitaUseCase;
import co.edu.unicartagena.citas.domain.model.Cita;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.CitaDtos.CancelarCitaRequest;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.CitaDtos.CitaRequest;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.CitaDtos.CitaResponse;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.mapper.RestMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Citas", description = "Agendamiento, cancelación y atención de citas")
public class CitaController {

    private final ProgramarCitaUseCase programarCita;
    private final GestionarEstadoCitaUseCase estadoCita;
    private final ConsultarCitaUseCase consultarCita;

    public CitaController(ProgramarCitaUseCase programarCita, GestionarEstadoCitaUseCase estadoCita,
                          ConsultarCitaUseCase consultarCita) {
        this.programarCita = programarCita;
        this.estadoCita = estadoCita;
        this.consultarCita = consultarCita;
    }

    @PostMapping("/citas")
    @Operation(summary = "Programar una cita")
    public ResponseEntity<CitaResponse> programar(@Valid @RequestBody CitaRequest request) {
        Cita cita = programarCita.programar(RestMapper.toCommand(request));
        return ResponseEntity.created(URI.create("/api/v1/citas/" + cita.getId()))
                .body(RestMapper.toResponse(cita));
    }

    @GetMapping("/citas")
    @Operation(summary = "Listar todas las citas")
    public List<CitaResponse> listar() {
        return consultarCita.listar().stream().map(RestMapper::toResponse).toList();
    }

    @GetMapping("/citas/{id}")
    @Operation(summary = "Consultar una cita por id")
    public CitaResponse obtener(@PathVariable Long id) {
        return RestMapper.toResponse(consultarCita.obtener(id));
    }

    @PatchMapping("/citas/{id}/cancelar")
    @Operation(summary = "Cancelar una cita (mínimo 2 horas de anticipación)")
    public CitaResponse cancelar(@PathVariable Long id, @Valid @RequestBody CancelarCitaRequest r) {
        return RestMapper.toResponse(estadoCita.cancelar(id, r.motivo()));
    }

    @PatchMapping("/citas/{id}/atender")
    @Operation(summary = "Marcar una cita como atendida")
    public CitaResponse atender(@PathVariable Long id) {
        return RestMapper.toResponse(estadoCita.marcarAtendida(id));
    }

    @GetMapping("/pacientes/{pacienteId}/citas")
    @Operation(summary = "Historial de citas de un paciente")
    public List<CitaResponse> citasPaciente(@PathVariable Long pacienteId) {
        return consultarCita.listarPorPaciente(pacienteId).stream().map(RestMapper::toResponse).toList();
    }

    @GetMapping("/medicos/{medicoId}/agenda")
    @Operation(summary = "Agenda de un médico en una fecha (yyyy-MM-dd)")
    public List<CitaResponse> agendaMedico(@PathVariable Long medicoId,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return consultarCita.agendaMedico(medicoId, fecha).stream().map(RestMapper::toResponse).toList();
    }
}
