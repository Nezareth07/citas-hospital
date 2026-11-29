package co.edu.unicartagena.citas.application.port.in;

import co.edu.unicartagena.citas.domain.model.Cita;

import java.time.LocalDate;
import java.util.List;

/**
 * Puerto de entrada: consultas de citas.
 */
public interface ConsultarCitaUseCase {
    Cita obtener(Long id);
    List<Cita> listar();
    List<Cita> listarPorPaciente(Long pacienteId);
    /** Agenda del médico para un día concreto. */
    List<Cita> agendaMedico(Long medicoId, LocalDate fecha);
}
