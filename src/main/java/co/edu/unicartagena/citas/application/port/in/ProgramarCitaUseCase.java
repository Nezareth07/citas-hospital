package co.edu.unicartagena.citas.application.port.in;

import co.edu.unicartagena.citas.domain.model.Cita;

/**
 * Puerto de entrada: programar una nueva cita.
 * Se separa en interfaces pequeñas por caso de uso (principio de segregación de interfaces).
 */
public interface ProgramarCitaUseCase {
    Cita programar(ProgramarCitaCommand command);
}
