package co.edu.unicartagena.citas.infrastructure.adapter.in.rest.mapper;

import co.edu.unicartagena.citas.application.port.in.ProgramarCitaCommand;
import co.edu.unicartagena.citas.domain.model.Cita;
import co.edu.unicartagena.citas.domain.model.Medico;
import co.edu.unicartagena.citas.domain.model.Paciente;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.CitaDtos.CitaRequest;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.CitaDtos.CitaResponse;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.MedicoDtos.MedicoRequest;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.MedicoDtos.MedicoResponse;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.PacienteDtos.PacienteRequest;
import co.edu.unicartagena.citas.infrastructure.adapter.in.rest.dto.PacienteDtos.PacienteResponse;

/**
 * Traduce entre los DTOs JSON y el modelo de dominio.
 */
public final class RestMapper {

    private RestMapper() {
    }

    public static Paciente toDomain(PacienteRequest r) {
        return new Paciente(null, r.tipoDocumento(), r.numeroDocumento(), r.nombres(), r.apellidos(),
                r.fechaNacimiento(), r.telefono(), r.email());
    }

    public static PacienteResponse toResponse(Paciente p) {
        return new PacienteResponse(p.getId(), p.getTipoDocumento(), p.getNumeroDocumento(), p.getNombres(),
                p.getApellidos(), p.getFechaNacimiento(), p.getTelefono(), p.getEmail());
    }

    public static Medico toDomain(MedicoRequest r) {
        return new Medico(null, r.registroMedico(), r.nombres(), r.apellidos(), r.especialidad(), true);
    }

    public static MedicoResponse toResponse(Medico m) {
        return new MedicoResponse(m.getId(), m.getRegistroMedico(), m.getNombres(), m.getApellidos(),
                m.getEspecialidad(), m.isActivo());
    }

    public static ProgramarCitaCommand toCommand(CitaRequest r) {
        return new ProgramarCitaCommand(r.pacienteId(), r.medicoId(), r.fechaHora(), r.motivo());
    }

    public static CitaResponse toResponse(Cita c) {
        return new CitaResponse(c.getId(), c.getPacienteId(), c.getMedicoId(), c.getFechaHora(), c.getMotivo(),
                c.getEstado(), c.getMotivoCancelacion(), c.getFechaCreacion());
    }
}
