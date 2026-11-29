package co.edu.unicartagena.citas.application.port.in;

import java.time.LocalDateTime;

/**
 * Datos de entrada para programar una cita (objeto inmutable).
 */
public record ProgramarCitaCommand(Long pacienteId, Long medicoId, LocalDateTime fechaHora, String motivo) {
}
