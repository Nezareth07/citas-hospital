package co.edu.unicartagena.citas.domain.port.out;

import co.edu.unicartagena.citas.domain.model.Cita;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Puerto de salida para la persistencia de citas.
 */
public interface CitaRepositoryPort {
    Cita guardar(Cita cita);
    Optional<Cita> buscarPorId(Long id);
    List<Cita> listar();
    List<Cita> listarPorPaciente(Long pacienteId);
    List<Cita> listarPorMedicoYFecha(Long medicoId, LocalDate fecha);
    /** ¿El médico ya tiene una cita PROGRAMADA en ese bloque horario? */
    boolean existeCitaProgramadaMedico(Long medicoId, LocalDateTime fechaHora);
    /** ¿El paciente ya tiene una cita PROGRAMADA ese día? */
    boolean existeCitaProgramadaPacienteEnFecha(Long pacienteId, LocalDate fecha);
    /** ¿El paciente tiene alguna cita PROGRAMADA pendiente? */
    boolean existenCitasProgramadasPaciente(Long pacienteId);
}
