package co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.mapper;

import co.edu.unicartagena.citas.domain.model.Cita;
import co.edu.unicartagena.citas.domain.model.Medico;
import co.edu.unicartagena.citas.domain.model.Paciente;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.entity.CitaEntity;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.entity.MedicoEntity;
import co.edu.unicartagena.citas.infrastructure.adapter.out.persistence.entity.PacienteEntity;

/**
 * Traduce entre el modelo de dominio y el modelo de persistencia (JPA).
 */
public final class PersistenceMapper {

    private PersistenceMapper() {
    }

    public static PacienteEntity toEntity(Paciente p) {
        PacienteEntity e = new PacienteEntity();
        e.setId(p.getId());
        e.setTipoDocumento(p.getTipoDocumento());
        e.setNumeroDocumento(p.getNumeroDocumento());
        e.setNombres(p.getNombres());
        e.setApellidos(p.getApellidos());
        e.setFechaNacimiento(p.getFechaNacimiento());
        e.setTelefono(p.getTelefono());
        e.setEmail(p.getEmail());
        return e;
    }

    public static Paciente toDomain(PacienteEntity e) {
        return new Paciente(e.getId(), e.getTipoDocumento(), e.getNumeroDocumento(), e.getNombres(),
                e.getApellidos(), e.getFechaNacimiento(), e.getTelefono(), e.getEmail());
    }

    public static MedicoEntity toEntity(Medico m) {
        MedicoEntity e = new MedicoEntity();
        e.setId(m.getId());
        e.setRegistroMedico(m.getRegistroMedico());
        e.setNombres(m.getNombres());
        e.setApellidos(m.getApellidos());
        e.setEspecialidad(m.getEspecialidad());
        e.setActivo(m.isActivo());
        return e;
    }

    public static Medico toDomain(MedicoEntity e) {
        return new Medico(e.getId(), e.getRegistroMedico(), e.getNombres(), e.getApellidos(),
                e.getEspecialidad(), e.isActivo());
    }

    public static CitaEntity toEntity(Cita c) {
        CitaEntity e = new CitaEntity();
        e.setId(c.getId());
        e.setPacienteId(c.getPacienteId());
        e.setMedicoId(c.getMedicoId());
        e.setFechaHora(c.getFechaHora());
        e.setMotivo(c.getMotivo());
        e.setEstado(c.getEstado());
        e.setMotivoCancelacion(c.getMotivoCancelacion());
        e.setFechaCreacion(c.getFechaCreacion());
        return e;
    }

    public static Cita toDomain(CitaEntity e) {
        return new Cita(e.getId(), e.getPacienteId(), e.getMedicoId(), e.getFechaHora(), e.getMotivo(),
                e.getEstado(), e.getMotivoCancelacion(), e.getFechaCreacion());
    }
}
