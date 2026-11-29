package co.edu.unicartagena.citas.application.port.in;

import co.edu.unicartagena.citas.domain.model.Cita;

/**
 * Puerto de entrada: cambios de estado de una cita.
 */
public interface GestionarEstadoCitaUseCase {
    Cita cancelar(Long citaId, String motivo);
    Cita marcarAtendida(Long citaId);
}
